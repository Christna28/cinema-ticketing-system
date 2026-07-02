package cinema.common;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

public class BookingRequest implements Serializable, Comparable<BookingRequest> {
    private final String requestId;
    private final String clientId;
    private final String showtimeId;
    private final List<String> seatIds;
    private final int priority;
    private final Instant timestamp;
    private String status;

    public BookingRequest(String requestId, String clientId, String showtimeId, List<String> seatIds, int priority) {
        this.requestId = requestId;
        this.clientId = clientId;
        this.showtimeId = showtimeId;
        this.seatIds = List.copyOf(seatIds);
        this.priority = priority;
        this.timestamp = Instant.now();
        this.status = "QUEUED";
    }

    public String getRequestId() {
        return requestId;
    }

    public String getClientId() {
        return clientId;
    }

    public String getShowtimeId() {
        return showtimeId;
    }

    public List<String> getSeatIds() {
        return seatIds;
    }

    public int getPriority() {
        return priority;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public int compareTo(BookingRequest other) {
        int byPriority = Integer.compare(other.priority, priority);
        if (byPriority != 0) {
            return byPriority;
        }
        return timestamp.compareTo(other.timestamp);
    }

    @Override
    public String toString() {
        return requestId + " | P" + priority + " | " + showtimeId + " | " + seatIds + " | " + status;
    }
}

