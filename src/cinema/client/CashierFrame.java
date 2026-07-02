package cinema.client;

import cinema.common.Command;
import cinema.common.Request;
import cinema.common.Response;
import cinema.common.Seat;
import cinema.common.SeatStatus;
import cinema.common.Showtime;
import cinema.common.TicketOrder;
import cinema.common.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CashierFrame extends JFrame {
    private final CinemaClientConnection connection;
    private final User user;
    private final String clientId;
    private final JComboBox<Showtime> showtimeCombo = new JComboBox<>();
    private final JPanel seatPanel = new JPanel();
    private final JTextArea output = new JTextArea(6, 45);
    private final JCheckBox vipCheck = new JCheckBox("VIP / urgent request");
    private final Map<String, JButton> seatButtons = new HashMap<>();
    private final List<String> lockedSeats = new ArrayList<>();
    private String selectedSeatId;

    public CashierFrame(CinemaClientConnection connection, User user, String clientId) {
        super("Cashier Client - " + user.getUsername());
        this.connection = connection;
        this.user = user;
        this.clientId = clientId;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(820, 640);
        setLocationRelativeTo(null);
        buildUi();
        loadShowtimes();
        new Timer(5000, event -> refreshSeats()).start();
    }

    private void buildUi() {
        output.setEditable(false);
        seatPanel.setBorder(BorderFactory.createTitledBorder("Seat Map"));

        JButton refreshButton = new JButton("Refresh");
        JButton lockButton = new JButton("Lock Seat");
        JButton confirmButton = new JButton("Confirm Booking");
        JButton releaseButton = new JButton("Release My Locks");

        refreshButton.addActionListener(event -> refreshSeats());
        lockButton.addActionListener(event -> lockSelectedSeat());
        confirmButton.addActionListener(event -> confirmBooking());
        releaseButton.addActionListener(event -> releaseLocks());
        showtimeCombo.addActionListener(event -> refreshSeats());

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(new JLabel("Showtime"), BorderLayout.WEST);
        top.add(showtimeCombo, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(refreshButton);
        actions.add(lockButton);
        actions.add(confirmButton);
        actions.add(releaseButton);
        actions.add(vipCheck);

        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        north.add(actions, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(seatPanel), BorderLayout.CENTER);
        add(new JScrollPane(output), BorderLayout.SOUTH);
    }

    private void loadShowtimes() {
        runAsync(() -> {
            Response response = connection.send(new Request(Command.LIST_SHOWTIMES).clientId(clientId));
            if (response.isSuccess()) {
                @SuppressWarnings("unchecked")
                List<Showtime> showtimes = (List<Showtime>) response.getPayload();
                SwingUtilities.invokeLater(() -> {
                    showtimeCombo.removeAllItems();
                    for (Showtime showtime : showtimes) {
                        showtimeCombo.addItem(showtime);
                    }
                    refreshSeats();
                });
            } else {
                log(response.getMessage());
            }
        });
    }

    private void refreshSeats() {
        Showtime showtime = selectedShowtime();
        if (showtime == null) {
            return;
        }
        runAsync(() -> {
            Response response = connection.send(new Request(Command.GET_SEATS)
                    .clientId(clientId)
                    .showtimeId(showtime.getShowtimeId()));
            if (response.isSuccess()) {
                @SuppressWarnings("unchecked")
                List<Seat> seats = (List<Seat>) response.getPayload();
                SwingUtilities.invokeLater(() -> drawSeats(seats));
            } else {
                log(response.getMessage());
            }
        });
    }

    private void drawSeats(List<Seat> seats) {
        seatButtons.clear();
        seatPanel.removeAll();
        int rows = (int) seats.stream().map(Seat::getRow).distinct().count();
        int cols = seats.stream().map(Seat::getNumber).max(Comparator.naturalOrder()).orElse(8);
        seatPanel.setLayout(new GridLayout(rows, cols, 8, 8));
        for (Seat seat : seats) {
            JButton button = new JButton(seat.getSeatId());
            button.setOpaque(true);
            button.setBackground(colorFor(seat));
            button.setForeground(Color.BLACK);
            button.setEnabled(seat.getStatus() != SeatStatus.SOLD);
            button.setToolTipText(seat.getStatus().name());
            button.addActionListener(event -> {
                selectedSeatId = seat.getSeatId();
                log("Selected seat " + selectedSeatId + " (" + seat.getStatus() + ")");
            });
            seatButtons.put(seat.getSeatId(), button);
            seatPanel.add(button);
        }
        seatPanel.revalidate();
        seatPanel.repaint();
    }

    private Color colorFor(Seat seat) {
        if (seat.getStatus() == SeatStatus.SOLD) {
            return new Color(170, 170, 170);
        }
        if (seat.getStatus() == SeatStatus.LOCKED) {
            if (clientId.equals(seat.getLockedByClientId())) {
                return new Color(120, 190, 255);
            }
            return new Color(255, 197, 94);
        }
        return new Color(132, 210, 140);
    }

    private void lockSelectedSeat() {
        Showtime showtime = selectedShowtime();
        if (showtime == null || selectedSeatId == null) {
            JOptionPane.showMessageDialog(this, "Please select a showtime and a seat first.");
            return;
        }
        int priority = vipCheck.isSelected() ? 10 : 1;
        runAsync(() -> {
            Response response = connection.send(new Request(Command.LOCK_SEAT)
                    .clientId(clientId)
                    .showtimeId(showtime.getShowtimeId())
                    .seatId(selectedSeatId)
                    .priority(priority));
            log(response.getMessage());
            if (response.isSuccess()) {
                lockedSeats.clear();
                lockedSeats.add(selectedSeatId);
                @SuppressWarnings("unchecked")
                List<Seat> seats = (List<Seat>) response.getPayload();
                SwingUtilities.invokeLater(() -> drawSeats(seats));
            } else {
                refreshSeats();
            }
        });
    }

    private void confirmBooking() {
        Showtime showtime = selectedShowtime();
        if (showtime == null || lockedSeats.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please lock a seat before confirming.");
            return;
        }
        Request request = new Request(Command.CONFIRM_BOOKING)
                .clientId(clientId)
                .showtimeId(showtime.getShowtimeId());
        lockedSeats.forEach(request::seatId);
        runAsync(() -> {
            Response response = connection.send(request);
            log(response.getMessage());
            if (response.isSuccess()) {
                TicketOrder order = (TicketOrder) response.getPayload();
                log("Ticket: " + order);
                lockedSeats.clear();
            }
            refreshSeats();
        });
    }

    private void releaseLocks() {
        Showtime showtime = selectedShowtime();
        if (showtime == null) {
            return;
        }
        runAsync(() -> {
            Response response = connection.send(new Request(Command.RELEASE_LOCKS)
                    .clientId(clientId)
                    .showtimeId(showtime.getShowtimeId()));
            log(response.getMessage());
            lockedSeats.clear();
            refreshSeats();
        });
    }

    private Showtime selectedShowtime() {
        return (Showtime) showtimeCombo.getSelectedItem();
    }

    private void log(String message) {
        SwingUtilities.invokeLater(() -> output.append(message + System.lineSeparator()));
    }

    private void runAsync(ThrowingRunnable runnable) {
        new Thread(() -> {
            try {
                runnable.run();
            } catch (Exception e) {
                log("Error: " + e.getMessage());
            }
        }).start();
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }
}

