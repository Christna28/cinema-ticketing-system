package cinema.common;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

public class TicketOrder implements Serializable {
    private final String orderId;
    private final String clientId;
    private final String showtimeId;
    private final List<String> seatIds;
    private final double totalPrice;
    private final String status;
    private final Instant createdAt;

    public TicketOrder(String orderId, String clientId, String showtimeId, List<String> seatIds, double totalPrice, String status) {
        this.orderId = orderId;
        this.clientId = clientId;
        this.showtimeId = showtimeId;
        this.seatIds = List.copyOf(seatIds);
        this.totalPrice = totalPrice;
        this.status = status;
        this.createdAt = Instant.now();
    }

    public String getOrderId() {
        return orderId;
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

    public double getTotalPrice() {
        return totalPrice;
    }

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return orderId + " | " + showtimeId + " | " + seatIds + " | RM " + String.format("%.2f", totalPrice);
    }
}

