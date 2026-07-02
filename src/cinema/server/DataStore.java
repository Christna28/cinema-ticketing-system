package cinema.server;

import cinema.common.Movie;
import cinema.common.Seat;
import cinema.common.SeatStatus;
import cinema.common.Showtime;
import cinema.common.TicketOrder;
import cinema.common.User;
import cinema.common.UserRole;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class DataStore {
    private final Map<String, User> usersByName = new HashMap<>();
    private final Map<String, Showtime> showtimes = new LinkedHashMap<>();
    private final Map<String, Map<String, Seat>> seatsByShowtime = new HashMap<>();
    private final List<TicketOrder> orders = Collections.synchronizedList(new ArrayList<>());

    public DataStore() {
        seedUsers();
        seedShowtimes();
    }

    private void seedUsers() {
        usersByName.put("cashier1", new User("U001", "cashier1", "123456", UserRole.CASHIER));
        usersByName.put("cashier2", new User("U002", "cashier2", "123456", UserRole.CASHIER));
        usersByName.put("admin", new User("U003", "admin", "admin123", UserRole.ADMIN));
        usersByName.put("manager", new User("U004", "manager", "manager123", UserRole.MANAGER));
    }

    private void seedShowtimes() {
        Movie movie1 = new Movie("M001", "The Distributed Mission", 118, "PG-13");
        Movie movie2 = new Movie("M002", "Concurrency Night", 105, "PG");
        Movie movie3 = new Movie("M003", "Replica City", 126, "PG-13");

        addShowtime(new Showtime("S001", movie1, "Hall 1", LocalDateTime.now().plusHours(2), 22.0), 5, 8);
        addShowtime(new Showtime("S002", movie2, "Hall 2", LocalDateTime.now().plusHours(4), 18.0), 4, 7);
        addShowtime(new Showtime("S003", movie3, "Hall 3", LocalDateTime.now().plusDays(1).plusHours(1), 25.0), 6, 8);
    }

    public synchronized Showtime createShowtime(String title, String hallName, LocalDateTime startTime, double price, int rows, int seatsPerRow) {
        String movieId = "M" + String.format("%03d", showtimes.size() + 1);
        String showtimeId = "S" + String.format("%03d", showtimes.size() + 1);
        Movie movie = new Movie(movieId, title, 110, "PG");
        Showtime showtime = new Showtime(showtimeId, movie, hallName, startTime, price);
        addShowtime(showtime, rows, seatsPerRow);
        return showtime;
    }

    private synchronized void addShowtime(Showtime showtime, int rows, int seatsPerRow) {
        showtimes.put(showtime.getShowtimeId(), showtime);
        Map<String, Seat> seatMap = new LinkedHashMap<>();
        for (int r = 0; r < rows; r++) {
            String row = String.valueOf((char) ('A' + r));
            for (int n = 1; n <= seatsPerRow; n++) {
                String seatId = row + n;
                seatMap.put(seatId, new Seat(seatId, row, n));
            }
        }
        seatsByShowtime.put(showtime.getShowtimeId(), seatMap);
    }

    public Optional<User> authenticate(String username, String password) {
        User user = usersByName.get(username);
        if (user == null || !user.getPassword().equals(password)) {
            return Optional.empty();
        }
        return Optional.of(user);
    }

    public List<Showtime> listShowtimes() {
        return new ArrayList<>(showtimes.values());
    }

    public Optional<Showtime> findShowtime(String showtimeId) {
        return Optional.ofNullable(showtimes.get(showtimeId));
    }

    public Map<String, Seat> seatMap(String showtimeId) {
        return seatsByShowtime.get(showtimeId);
    }

    public List<Seat> copySeats(String showtimeId) {
        Collection<Seat> seats = seatsByShowtime.getOrDefault(showtimeId, Map.of()).values();
        return seats.stream()
                .sorted(Comparator.comparing(Seat::getRow).thenComparingInt(Seat::getNumber))
                .map(Seat::new)
                .toList();
    }

    public void addOrder(TicketOrder order) {
        orders.add(order);
    }

    public List<TicketOrder> listOrders() {
        synchronized (orders) {
            return new ArrayList<>(orders);
        }
    }

    public List<String> showtimeSummaries() {
        List<String> summaries = new ArrayList<>();
        for (Showtime showtime : listShowtimes()) {
            List<Seat> seats = copySeats(showtime.getShowtimeId());
            long available = seats.stream().filter(seat -> seat.getStatus() == SeatStatus.AVAILABLE).count();
            long locked = seats.stream().filter(seat -> seat.getStatus() == SeatStatus.LOCKED).count();
            long sold = seats.stream().filter(seat -> seat.getStatus() == SeatStatus.SOLD).count();
            summaries.add(showtime.getShowtimeId() + " | " + showtime + " | Available=" + available
                    + ", Locked=" + locked + ", Sold=" + sold);
        }
        return summaries;
    }
}
