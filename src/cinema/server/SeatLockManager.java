package cinema.server;

import cinema.common.Seat;
import cinema.common.SeatLock;
import cinema.common.SeatStatus;
import cinema.common.Showtime;
import cinema.common.TicketOrder;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

public class SeatLockManager {
    private static final long LOCK_TIMEOUT_MILLIS = 60_000L;

    private final DataStore dataStore;
    private final ReplicationManager replicationManager;
    private final Map<String, SeatLock> activeLocks = new java.util.HashMap<>();
    private final ReentrantLock stateLock = new ReentrantLock(true);

    public SeatLockManager(DataStore dataStore, ReplicationManager replicationManager) {
        this.dataStore = dataStore;
        this.replicationManager = replicationManager;
    }

    public boolean tryLockSeats(String showtimeId, List<String> seatIds, String clientId) {
        stateLock.lock();
        try {
            if (seatIds.isEmpty()) {
                return false;
            }
            expireLocks();
            Map<String, Seat> seatMap = dataStore.seatMap(showtimeId);
            if (seatMap == null) {
                return false;
            }
            for (String seatId : seatIds) {
                Seat seat = seatMap.get(seatId);
                if (seat == null || seat.getStatus() != SeatStatus.AVAILABLE) {
                    return false;
                }
            }
            for (String seatId : seatIds) {
                Seat seat = seatMap.get(seatId);
                SeatLock lock = new SeatLock(UUID.randomUUID().toString(), showtimeId, seatId, clientId, LOCK_TIMEOUT_MILLIS);
                activeLocks.put(lockKey(showtimeId, seatId), lock);
                seat.setStatus(SeatStatus.LOCKED);
                seat.setLockedByClientId(clientId);
            }
            replicationManager.replicate("LOCK_SEATS", showtimeId + "," + seatIds + ",client=" + clientId);
            return true;
        } finally {
            stateLock.unlock();
        }
    }

    public int releaseLocksForClient(String clientId) {
        stateLock.lock();
        try {
            int released = 0;
            Iterator<SeatLock> iterator = activeLocks.values().iterator();
            while (iterator.hasNext()) {
                SeatLock lock = iterator.next();
                if (lock.getClientId().equals(clientId)) {
                    restoreAvailable(lock);
                    iterator.remove();
                    released++;
                    replicationManager.replicate("RELEASE_LOCK", lock.getShowtimeId() + "," + lock.getSeatId());
                }
            }
            return released;
        } finally {
            stateLock.unlock();
        }
    }

    public TicketOrder confirmBooking(String showtimeId, List<String> seatIds, String clientId) {
        stateLock.lock();
        try {
            expireLocks();
            Map<String, Seat> seatMap = dataStore.seatMap(showtimeId);
            Showtime showtime = dataStore.findShowtime(showtimeId).orElse(null);
            if (seatMap == null || showtime == null) {
                return null;
            }
            for (String seatId : seatIds) {
                SeatLock lock = activeLocks.get(lockKey(showtimeId, seatId));
                Seat seat = seatMap.get(seatId);
                if (lock == null || seat == null || !lock.getClientId().equals(clientId)) {
                    return null;
                }
            }
            for (String seatId : seatIds) {
                Seat seat = seatMap.get(seatId);
                seat.setStatus(SeatStatus.SOLD);
                seat.setLockedByClientId(null);
                activeLocks.remove(lockKey(showtimeId, seatId));
            }
            TicketOrder order = new TicketOrder(
                    "ORD-" + System.currentTimeMillis(),
                    clientId,
                    showtimeId,
                    new ArrayList<>(seatIds),
                    seatIds.size() * showtime.getPrice(),
                    "PAID");
            dataStore.addOrder(order);
            replicationManager.replicate("CONFIRM_BOOKING", order.toString());
            replicationManager.writeSnapshot(dataStore);
            return order;
        } finally {
            stateLock.unlock();
        }
    }

    public void expireLocks() {
        stateLock.lock();
        try {
            expireLocksLocked();
        } finally {
            stateLock.unlock();
        }
    }

    public int activeLockCount() {
        stateLock.lock();
        try {
            expireLocks();
            return activeLocks.size();
        } finally {
            stateLock.unlock();
        }
    }

    private void restoreAvailable(SeatLock lock) {
        Map<String, Seat> seatMap = dataStore.seatMap(lock.getShowtimeId());
        if (seatMap == null) {
            return;
        }
        Seat seat = seatMap.get(lock.getSeatId());
        if (seat != null && seat.getStatus() == SeatStatus.LOCKED) {
            seat.setStatus(SeatStatus.AVAILABLE);
            seat.setLockedByClientId(null);
        }
    }

    private void expireLocksLocked() {
        Iterator<SeatLock> iterator = activeLocks.values().iterator();
        while (iterator.hasNext()) {
            SeatLock lock = iterator.next();
            if (lock.isExpired()) {
                restoreAvailable(lock);
                iterator.remove();
                replicationManager.replicate("LOCK_TIMEOUT_RELEASE", lock.getShowtimeId() + "," + lock.getSeatId());
            }
        }
    }

    private String lockKey(String showtimeId, String seatId) {
        return showtimeId + "::" + seatId;
    }
}
