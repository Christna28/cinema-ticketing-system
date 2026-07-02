package cinema.server;

import cinema.common.Seat;
import cinema.common.Showtime;
import cinema.common.TicketOrder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.List;

public class ReplicationManager {
    private final Path replicaDirectory;
    private final Path transactionLog;
    private volatile String lastMessage = "No replication event yet.";

    public ReplicationManager(Path replicaDirectory) {
        this.replicaDirectory = replicaDirectory;
        this.transactionLog = replicaDirectory.resolve("transactions.log");
        try {
            Files.createDirectories(replicaDirectory);
            if (!Files.exists(transactionLog)) {
                Files.createFile(transactionLog);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot prepare replica directory: " + replicaDirectory, e);
        }
    }

    public synchronized void replicate(String operationType, String payload) {
        String line = Instant.now() + " | " + operationType + " | " + payload + System.lineSeparator();
        try {
            Files.writeString(transactionLog, line, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
            lastMessage = operationType + " replicated at " + Instant.now();
        } catch (IOException e) {
            lastMessage = "Replication failed: " + e.getMessage();
        }
    }

    public synchronized void writeSnapshot(DataStore dataStore) {
        Path seatSnapshot = replicaDirectory.resolve("seat_status_snapshot.txt");
        Path orderSnapshot = replicaDirectory.resolve("orders_snapshot.txt");
        StringBuilder seats = new StringBuilder();
        for (Showtime showtime : dataStore.listShowtimes()) {
            List<Seat> showtimeSeats = dataStore.copySeats(showtime.getShowtimeId());
            seats.append("SHOWTIME ").append(showtime.getShowtimeId()).append(System.lineSeparator());
            for (Seat seat : showtimeSeats) {
                seats.append(seat.getSeatId()).append("=").append(seat.getStatus()).append(System.lineSeparator());
            }
        }

        StringBuilder orders = new StringBuilder();
        for (TicketOrder order : dataStore.listOrders()) {
            orders.append(order).append(System.lineSeparator());
        }

        try {
            Files.writeString(seatSnapshot, seats.toString(), StandardCharsets.UTF_8);
            Files.writeString(orderSnapshot, orders.toString(), StandardCharsets.UTF_8);
            lastMessage = "Snapshots saved at " + Instant.now();
        } catch (IOException e) {
            lastMessage = "Snapshot failed: " + e.getMessage();
        }
    }

    public String restoreSummary() {
        boolean hasSeatSnapshot = Files.exists(replicaDirectory.resolve("seat_status_snapshot.txt"));
        boolean hasOrderSnapshot = Files.exists(replicaDirectory.resolve("orders_snapshot.txt"));
        lastMessage = "Restore checked: seatSnapshot=" + hasSeatSnapshot + ", orderSnapshot=" + hasOrderSnapshot;
        return lastMessage;
    }

    public String replicaDirectory() {
        return replicaDirectory.toAbsolutePath().toString();
    }

    public String lastMessage() {
        return lastMessage;
    }
}

