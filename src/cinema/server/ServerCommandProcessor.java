package cinema.server;

import cinema.common.BookingRequest;
import cinema.common.Command;
import cinema.common.MonitorSnapshot;
import cinema.common.Request;
import cinema.common.Response;
import cinema.common.Seat;
import cinema.common.TicketOrder;
import cinema.common.User;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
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
                case ADD_SHOWTIME -> addShowtime(request);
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
        List<String> uniqueSeatIds = new ArrayList<>(new LinkedHashSet<>(request.getSeatIds()));
        BookingRequest bookingRequest = new BookingRequest(
                "REQ-" + UUID.randomUUID().toString().substring(0, 8),
                request.getClientId(),
                request.getShowtimeId(),
                uniqueSeatIds,
                request.getPriority());
        BookingRequest scheduled = scheduler.schedule(bookingRequest);
        boolean locked = seatLockManager.tryLockSeats(scheduled.getShowtimeId(), scheduled.getSeatIds(), scheduled.getClientId());
        scheduler.markCompleted(scheduled, locked);
        if (!locked) {
            return Response.fail("One or more selected seats are already locked or sold.");
        }
        return Response.ok("Seats " + scheduled.getSeatIds() + " locked for 60 seconds.", dataStore.copySeats(request.getShowtimeId()));
    }

    private Response releaseLocks(Request request) {
        int released = seatLockManager.releaseLocksForClient(request.getClientId());
        return Response.ok("Released " + released + " lock(s).", dataStore.copySeats(request.getShowtimeId()));
    }

    private Response confirmBooking(Request request) {
        List<String> uniqueSeatIds = new ArrayList<>(new LinkedHashSet<>(request.getSeatIds()));
        if (uniqueSeatIds.isEmpty()) {
            return Response.fail("Booking failed. Please lock at least one seat before confirming payment.");
        }
        TicketOrder order = seatLockManager.confirmBooking(request.getShowtimeId(), uniqueSeatIds, request.getClientId());
        if (order == null) {
            return Response.fail("Booking failed. Please lock the seat before confirming payment.");
        }
        return Response.ok("Booking confirmed: " + order.getOrderId(), order);
    }

    private Response addShowtime(Request request) {
        String title = request.getAttributes().getOrDefault("title", "").trim();
        String hall = request.getAttributes().getOrDefault("hall", "").trim();
        String start = request.getAttributes().getOrDefault("start", "").trim();
        String priceText = request.getAttributes().getOrDefault("price", "").trim();
        String rowsText = request.getAttributes().getOrDefault("rows", "5").trim();
        String seatsText = request.getAttributes().getOrDefault("seatsPerRow", "8").trim();
        if (title.isBlank() || hall.isBlank() || start.isBlank() || priceText.isBlank()) {
            return Response.fail("Please fill movie title, hall, start time, and price.");
        }
        LocalDateTime startTime;
        double price;
        int rows;
        int seatsPerRow;
        try {
            startTime = LocalDateTime.parse(start, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            price = Double.parseDouble(priceText);
            rows = Math.max(3, Math.min(8, Integer.parseInt(rowsText)));
            seatsPerRow = Math.max(5, Math.min(12, Integer.parseInt(seatsText)));
        } catch (DateTimeParseException | NumberFormatException ex) {
            return Response.fail("Invalid showtime input. Use start time yyyy-MM-dd HH:mm and numeric price/seat values.");
        }
        if (price <= 0) {
            return Response.fail("Price must be greater than 0.");
        }
        var showtime = dataStore.createShowtime(title, hall, startTime, price, rows, seatsPerRow);
        replicationManager.replicate("ADD_SHOWTIME", showtime.toString());
        replicationManager.writeSnapshot(dataStore);
        return Response.ok("Showtime added: " + showtime.getShowtimeId(), dataStore.listShowtimes());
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
                dataStore.showtimeSummaries(),
                replicationManager.replicaDirectory(),
                replicationManager.lastMessage());
        return Response.ok("Monitor snapshot loaded.", snapshot);
    }
}
