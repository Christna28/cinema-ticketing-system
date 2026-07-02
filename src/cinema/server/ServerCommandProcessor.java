package cinema.server;

import cinema.common.BookingRequest;
import cinema.common.Command;
import cinema.common.MonitorSnapshot;
import cinema.common.Request;
import cinema.common.Response;
import cinema.common.Seat;
import cinema.common.TicketOrder;
import cinema.common.User;

import java.util.List;
import java.util.UUID;

public class ServerCommandProcessor {
    private final DataStore dataStore;
    private final SeatLockManager seatLockManager;
    private final BookingRequestScheduler scheduler;
    private final ReplicationManager replicationManager;

    public ServerCommandProcessor(
            DataStore dataStore,
            SeatLockManager seatLockManager,
            BookingRequestScheduler scheduler,
            ReplicationManager replicationManager) {
        this.dataStore = dataStore;
        this.seatLockManager = seatLockManager;
        this.scheduler = scheduler;
        this.replicationManager = replicationManager;
    }

    public Response process(Request request) {
        try {
            return switch (request.getCommand()) {
                case LOGIN -> login(request);
                case LIST_SHOWTIMES -> Response.ok("Showtimes loaded.", dataStore.listShowtimes());
                case GET_SEATS -> seats(request);
                case LOCK_SEAT -> lockSeat(request);
                case RELEASE_LOCKS -> releaseLocks(request);
                case CONFIRM_BOOKING -> confirmBooking(request);
                case GET_MONITOR -> monitor();
                case RESTORE_FROM_REPLICA -> Response.ok(replicationManager.restoreSummary(), null);
            };
        } catch (RuntimeException ex) {
            return Response.fail("Server error: " + ex.getMessage());
        }
    }

    private Response login(Request request) {
        return dataStore.authenticate(request.getUsername(), request.getPassword())
                .<Response>map(user -> Response.ok("Login successful.", user))
                .orElseGet(() -> Response.fail("Invalid username or password."));
    }

    private Response seats(Request request) {
        seatLockManager.expireLocks();
        List<Seat> seats = dataStore.copySeats(request.getShowtimeId());
        if (seats.isEmpty()) {
            return Response.fail("No seats found for this showtime.");
        }
        return Response.ok("Seat map loaded.", seats);
    }

    private Response lockSeat(Request request) {
        if (request.getSeatIds().isEmpty()) {
            return Response.fail("Please select a seat first.");
        }
        BookingRequest bookingRequest = new BookingRequest(
                "REQ-" + UUID.randomUUID().toString().substring(0, 8),
                request.getClientId(),
                request.getShowtimeId(),
                request.getSeatIds(),
                request.getPriority());
        BookingRequest scheduled = scheduler.schedule(bookingRequest);
        String seatId = scheduled.getSeatIds().get(0);
        boolean locked = seatLockManager.tryLockSeat(scheduled.getShowtimeId(), seatId, scheduled.getClientId());
        scheduler.markCompleted(scheduled, locked);
        if (!locked) {
            return Response.fail("Seat " + seatId + " is already locked or sold.");
        }
        return Response.ok("Seat " + seatId + " locked for 60 seconds.", dataStore.copySeats(request.getShowtimeId()));
    }

    private Response releaseLocks(Request request) {
        int released = seatLockManager.releaseLocksForClient(request.getClientId());
        return Response.ok("Released " + released + " lock(s).", dataStore.copySeats(request.getShowtimeId()));
    }

    private Response confirmBooking(Request request) {
        TicketOrder order = seatLockManager.confirmBooking(request.getShowtimeId(), request.getSeatIds(), request.getClientId());
        if (order == null) {
            return Response.fail("Booking failed. Please lock the seat before confirming payment.");
        }
        return Response.ok("Booking confirmed: " + order.getOrderId(), order);
    }

    private Response monitor() {
        List<String> recentOrders = dataStore.listOrders().stream()
                .map(TicketOrder::toString)
                .limit(20)
                .toList();
        MonitorSnapshot snapshot = new MonitorSnapshot(
                dataStore.listShowtimes().size(),
                dataStore.listOrders().size(),
                seatLockManager.activeLockCount(),
                scheduler.recentHistory(),
                recentOrders,
                replicationManager.replicaDirectory(),
                replicationManager.lastMessage());
        return Response.ok("Monitor snapshot loaded.", snapshot);
    }
}
