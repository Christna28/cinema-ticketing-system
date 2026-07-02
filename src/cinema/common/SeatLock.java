package cinema.common;

import java.io.Serializable;
import java.time.Instant;

public class SeatLock implements Serializable {
    private final String lockId;
    private final String showtimeId;
    private final String seatId;
    private final String clientId;
    private final Instant lockTime;
    private final long timeoutMillis;

    public SeatLock(String lockId, String showtimeId, String seatId, String clientId, long timeoutMillis) {
        this.lockId = lockId;
        this.showtimeId = showtimeId;
        this.seatId = seatId;
        this.clientId = clientId;
        this.timeoutMillis = timeoutMillis;
        this.lockTime = Instant.now();
    }

    public String getLockId() {
        return lockId;
    }

    public String getShowtimeId() {
        return showtimeId;
    }

    public String getSeatId() {
        return seatId;
    }

    public String getClientId() {
        return clientId;
    }

    public Instant getLockTime() {
        return lockTime;
    }

    public boolean isExpired() {
        return Instant.now().toEpochMilli() - lockTime.toEpochMilli() > timeoutMillis;
    }
}

