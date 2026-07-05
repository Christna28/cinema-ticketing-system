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
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class CashierFrame extends JFrame {
    private final CinemaClientConnection connection;
    private final User user;
    private final String clientId;
    private final JComboBox<Showtime> showtimeCombo = new JComboBox<>();
    private final JPanel seatPanel = new JPanel();
    private final JTextArea output = new JTextArea(7, 34);
    private final JCheckBox vipCheck = new JCheckBox("VIP / urgent request");
    private final Set<String> selectedSeats = new LinkedHashSet<>();
    private final Set<String> lockedSeats = new LinkedHashSet<>();
    private final DefaultListModel<String> selectedModel = new DefaultListModel<>();
    private final JLabel movieLabel = UiTheme.section("-");
    private final JLabel hallLabel = UiTheme.muted("-");
    private final JLabel timeLabel = UiTheme.muted("-");
    private final JLabel priceLabel = UiTheme.section("RM 0.00");
    private final JLabel seatCountLabel = UiTheme.section("0");
    private final JLabel totalLabel = UiTheme.title("RM 0.00");
    private final JLabel availabilityLabel = UiTheme.muted("Available 0 | Locked 0 | Sold 0");
    private final JTextField customerNameField = new JTextField("Walk-in customer");
    private final JTextField phoneField = new JTextField("-");
    private final JComboBox<String> paymentBox = new JComboBox<>(new String[]{"Cash", "Card", "E-wallet"});
    private final Timer refreshTimer;

    public CashierFrame(CinemaClientConnection connection, User user, String clientId) {
        super("StarLite Ticketing - " + user.getUsername());
        this.connection = connection;
        this.user = user;
        this.clientId = clientId;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1180, 760);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UiTheme.BACKGROUND);
        buildUi();
        loadShowtimes();
        refreshTimer = new Timer(5000, event -> refreshSeats());
        refreshTimer.start();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                refreshTimer.stop();
            }
        });
    }

    private void buildUi() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.PRIMARY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        JLabel title = new JLabel("Cashier Booking Console");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        JLabel userLabel = new JLabel(user.getUsername() + " | client " + clientId);
        userLabel.setForeground(new Color(220, 230, 246));
        header.add(title, BorderLayout.WEST);
        header.add(userLabel, BorderLayout.EAST);

        JPanel showtimeCard = UiTheme.card();
        showtimeCard.setLayout(new BorderLayout(10, 10));
        showtimeCard.add(UiTheme.section("Showtime"), BorderLayout.NORTH);
        showtimeCard.add(showtimeCombo, BorderLayout.CENTER);

        JPanel detailCard = UiTheme.card();
        detailCard.setLayout(new GridLayout(8, 1, 6, 6));
        detailCard.add(UiTheme.muted("Movie"));
        detailCard.add(movieLabel);
        detailCard.add(UiTheme.muted("Hall / Time"));
        detailCard.add(hallLabel);
        detailCard.add(timeLabel);
        detailCard.add(UiTheme.muted("Ticket total"));
        detailCard.add(priceLabel);
        detailCard.add(availabilityLabel);

        JPanel legendCard = UiTheme.card();
        legendCard.setLayout(new GridLayout(5, 1, 4, 4));
        legendCard.add(UiTheme.section("Seat Legend"));
        legendCard.add(legend("Available", UiTheme.AVAILABLE));
        legendCard.add(legend("Selected", UiTheme.SELECTED));
        legendCard.add(legend("Locked", UiTheme.LOCKED));
        legendCard.add(legend("Sold", UiTheme.SOLD));

        JPanel left = new JPanel(new GridLayout(3, 1, 12, 12));
        left.setBackground(UiTheme.BACKGROUND);
        left.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 8));
        left.add(showtimeCard);
        left.add(detailCard);
        left.add(legendCard);

        JPanel screen = new JPanel(new BorderLayout());
        screen.setBackground(new Color(33, 39, 52));
        screen.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel screenLabel = new JLabel("SCREEN", JLabel.CENTER);
        screenLabel.setForeground(Color.WHITE);
        screenLabel.setFont(screenLabel.getFont().deriveFont(Font.BOLD, 14f));
        screen.add(screenLabel, BorderLayout.CENTER);

        JPanel center = UiTheme.card();
        center.setLayout(new BorderLayout(12, 12));
        center.add(screen, BorderLayout.NORTH);
        center.add(new JScrollPane(seatPanel), BorderLayout.CENTER);

        JPanel right = buildOrderPanel();

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, center, right);
        split.setResizeWeight(0.72);
        split.setBorder(null);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(UiTheme.BACKGROUND);
        body.add(left, BorderLayout.WEST);
        body.add(split, BorderLayout.CENTER);

        showtimeCombo.addActionListener(event -> {
            clearSelection();
            updateShowtimeDetails();
            refreshSeats();
        });

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    private JPanel buildOrderPanel() {
        JPanel right = new JPanel(new BorderLayout(12, 12));
        right.setBackground(UiTheme.BACKGROUND);
        right.setBorder(BorderFactory.createEmptyBorder(16, 8, 16, 16));

        JPanel orderCard = UiTheme.card();
        orderCard.setLayout(new BorderLayout(10, 10));

        JPanel customer = new JPanel(new GridLayout(6, 1, 6, 6));
        customer.setOpaque(false);
        customer.add(UiTheme.section("Customer"));
        customer.add(customerNameField);
        customer.add(phoneField);
        customer.add(paymentBox);
        customer.add(vipCheck);
        customer.add(UiTheme.muted("VIP requests enter the scheduler with higher priority."));

        JList<String> selectedList = new JList<>(selectedModel);
        selectedList.setVisibleRowCount(5);
        selectedList.setBorder(UiTheme.lineBorder());

        JPanel totals = new JPanel(new GridLayout(4, 2, 8, 8));
        totals.setOpaque(false);
        totals.add(UiTheme.muted("Seats"));
        totals.add(seatCountLabel);
        totals.add(UiTheme.muted("Total"));
        totals.add(totalLabel);

        JButton lockButton = new JButton("Lock Selected Seats");
        JButton confirmButton = new JButton("Confirm Payment");
        JButton releaseButton = new JButton("Release Locks");
        JButton refreshButton = new JButton("Refresh");
        UiTheme.stylePrimaryButton(lockButton);
        UiTheme.stylePrimaryButton(confirmButton);
        UiTheme.styleSecondaryButton(releaseButton);
        UiTheme.styleSecondaryButton(refreshButton);
        lockButton.addActionListener(event -> lockSelectedSeats());
        confirmButton.addActionListener(event -> confirmBooking());
        releaseButton.addActionListener(event -> releaseLocks());
        refreshButton.addActionListener(event -> refreshSeats());

        JPanel buttons = new JPanel(new GridLayout(4, 1, 8, 8));
        buttons.setOpaque(false);
        buttons.add(lockButton);
        buttons.add(confirmButton);
        buttons.add(releaseButton);
        buttons.add(refreshButton);

        JPanel summary = new JPanel(new BorderLayout(8, 8));
        summary.setOpaque(false);
        summary.add(UiTheme.section("Selected Seats"), BorderLayout.NORTH);
        summary.add(new JScrollPane(selectedList), BorderLayout.CENTER);
        summary.add(totals, BorderLayout.SOUTH);

        orderCard.add(customer, BorderLayout.NORTH);
        orderCard.add(summary, BorderLayout.CENTER);
        orderCard.add(buttons, BorderLayout.SOUTH);

        UiTheme.styleLog(output);
        JPanel logCard = UiTheme.card();
        logCard.setLayout(new BorderLayout(8, 8));
        logCard.add(UiTheme.section("Activity Log"), BorderLayout.NORTH);
        logCard.add(new JScrollPane(output), BorderLayout.CENTER);

        right.add(orderCard, BorderLayout.CENTER);
        right.add(logCard, BorderLayout.SOUTH);
        return right;
    }

    private JPanel legend(String text, Color color) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setOpaque(false);
        JLabel swatch = new JLabel("  ");
        swatch.setOpaque(true);
        swatch.setBackground(color);
        swatch.setBorder(UiTheme.lineBorder());
        row.add(swatch);
        row.add(new JLabel(text));
        return row;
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
                    updateShowtimeDetails();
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
        seatPanel.removeAll();
        int rows = (int) seats.stream().map(Seat::getRow).distinct().count();
        int cols = seats.stream().map(Seat::getNumber).max(Comparator.naturalOrder()).orElse(8);
        seatPanel.setLayout(new GridLayout(rows, cols, 9, 9));
        long available = 0;
        long locked = 0;
        long sold = 0;
        for (Seat seat : seats) {
            if (seat.getStatus() == SeatStatus.AVAILABLE) {
                available++;
            } else if (seat.getStatus() == SeatStatus.LOCKED) {
                locked++;
            } else if (seat.getStatus() == SeatStatus.SOLD) {
                sold++;
            }
            JButton button = new JButton(seat.getSeatId());
            button.setOpaque(true);
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createCompoundBorder(UiTheme.lineBorder(), BorderFactory.createEmptyBorder(8, 8, 8, 8)));
            button.setBackground(colorFor(seat));
            button.setForeground(Color.BLACK);
            button.setEnabled(seat.getStatus() == SeatStatus.AVAILABLE || clientId.equals(seat.getLockedByClientId()));
            button.setToolTipText(seat.getSeatId() + " - " + seat.getStatus());
            button.addActionListener(event -> toggleSeat(seat));
            seatPanel.add(button);
        }
        availabilityLabel.setText("Available " + available + " | Locked " + locked + " | Sold " + sold);
        seatPanel.revalidate();
        seatPanel.repaint();
    }

    private Color colorFor(Seat seat) {
        if (seat.getStatus() == SeatStatus.SOLD) {
            return UiTheme.SOLD;
        }
        if (seat.getStatus() == SeatStatus.LOCKED) {
            return clientId.equals(seat.getLockedByClientId()) ? UiTheme.SELECTED : UiTheme.LOCKED;
        }
        if (selectedSeats.contains(seat.getSeatId())) {
            return UiTheme.SELECTED;
        }
        return UiTheme.AVAILABLE;
    }

    private void toggleSeat(Seat seat) {
        if (seat.getStatus() == SeatStatus.SOLD) {
            return;
        }
        if (seat.getStatus() == SeatStatus.LOCKED && !clientId.equals(seat.getLockedByClientId())) {
            log("Seat " + seat.getSeatId() + " is locked by another client.");
            return;
        }
        String seatId = seat.getSeatId();
        if (selectedSeats.contains(seatId)) {
            selectedSeats.remove(seatId);
        } else {
            selectedSeats.add(seatId);
        }
        updateSelectionSummary();
        refreshSeats();
    }

    private void lockSelectedSeats() {
        Showtime showtime = selectedShowtime();
        if (showtime == null || selectedSeats.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select one or more available seats first.");
            return;
        }
        int priority = vipCheck.isSelected() ? 10 : 1;
        Request request = new Request(Command.LOCK_SEAT)
                .clientId(clientId)
                .showtimeId(showtime.getShowtimeId())
                .priority(priority);
        selectedSeats.forEach(request::seatId);
        List<String> seatsToLock = new ArrayList<>(selectedSeats);
        runAsync(() -> {
            Response response = connection.send(request);
            log(response.getMessage());
            if (response.isSuccess()) {
                lockedSeats.clear();
                lockedSeats.addAll(seatsToLock);
                selectedSeats.clear();
                selectedSeats.addAll(seatsToLock);
                @SuppressWarnings("unchecked")
                List<Seat> seats = (List<Seat>) response.getPayload();
                SwingUtilities.invokeLater(() -> {
                    updateSelectionSummary();
                    drawSeats(seats);
                });
            } else {
                refreshSeats();
            }
        });
    }

    private void confirmBooking() {
        Showtime showtime = selectedShowtime();
        if (showtime == null || lockedSeats.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please lock selected seats before confirming payment.");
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
                log("Ticket issued for " + customerNameField.getText().trim()
                        + " via " + paymentBox.getSelectedItem() + ": " + order);
                selectedSeats.clear();
                lockedSeats.clear();
                SwingUtilities.invokeLater(this::updateSelectionSummary);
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
            selectedSeats.clear();
            lockedSeats.clear();
            SwingUtilities.invokeLater(this::updateSelectionSummary);
            refreshSeats();
        });
    }

    private void updateShowtimeDetails() {
        Showtime showtime = selectedShowtime();
        if (showtime == null) {
            return;
        }
        movieLabel.setText(showtime.getMovie().getTitle());
        hallLabel.setText(showtime.getHallName());
        timeLabel.setText(showtime.getStartTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        updateSelectionSummary();
    }

    private void updateSelectionSummary() {
        Showtime showtime = selectedShowtime();
        selectedModel.clear();
        selectedSeats.forEach(selectedModel::addElement);
        int count = selectedSeats.size();
        double price = showtime == null ? 0 : showtime.getPrice();
        double total = count * price;
        seatCountLabel.setText(String.valueOf(count));
        if (count > 0) {
            priceLabel.setText("RM " + String.format("%.2f", total) + " (" + count + " ticket" + (count == 1 ? "" : "s") + ")");
        } else {
            priceLabel.setText("RM " + String.format("%.2f", price) + " / ticket");
        }
        totalLabel.setText("RM " + String.format("%.2f", total));
    }

    private void clearSelection() {
        selectedSeats.clear();
        lockedSeats.clear();
        selectedModel.clear();
        updateSelectionSummary();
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
