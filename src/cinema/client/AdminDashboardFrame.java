package cinema.client;

import cinema.common.Command;
import cinema.common.MonitorSnapshot;
import cinema.common.Request;
import cinema.common.Response;
import cinema.common.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AdminDashboardFrame extends JFrame {
    private final CinemaClientConnection connection;
    private final User user;
    private final String clientId;
    private final JLabel showtimeCount = UiTheme.title("0");
    private final JLabel orderCount = UiTheme.title("0");
    private final JLabel lockCount = UiTheme.title("0");
    private final JLabel replicationStatus = UiTheme.muted("-");
    private final JTextArea showtimeArea = new JTextArea();
    private final JTextArea orderArea = new JTextArea();
    private final JTextArea schedulerArea = new JTextArea();
    private final JTextArea replicationArea = new JTextArea();
    private final JTextField titleField = new JTextField("Midnight Algorithm");
    private final JTextField hallField = new JTextField("Hall 4");
    private final JTextField startField = new JTextField(LocalDateTime.now().plusHours(3).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
    private final JTextField priceField = new JTextField("21.00");
    private final JTextField rowsField = new JTextField("5");
    private final JTextField seatsField = new JTextField("8");
    private final Timer refreshTimer;

    public AdminDashboardFrame(CinemaClientConnection connection, User user, String clientId) {
        super(user.getRole() + " Dashboard - " + user.getUsername());
        this.connection = connection;
        this.user = user;
        this.clientId = clientId;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1120, 720);
        setMinimumSize(new java.awt.Dimension(960, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UiTheme.BACKGROUND);
        buildUi();
        refreshMonitor();
        refreshTimer = new Timer(4000, event -> refreshMonitor());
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
        JLabel title = new JLabel("Cinema Operations Dashboard");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        JLabel userLabel = new JLabel(user.getUsername() + " | " + user.getRole());
        userLabel.setForeground(new Color(220, 230, 246));
        header.add(title, BorderLayout.WEST);
        header.add(userLabel, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Overview", overviewTab());
        tabs.addTab("Showtimes", showtimeTab());
        tabs.addTab("Orders", textTab(orderArea));
        tabs.addTab("Scheduling", textTab(schedulerArea));
        tabs.addTab("Replication", replicationTab());

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel overviewTab() {
        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBackground(UiTheme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 14));
        cards.setOpaque(false);
        cards.add(metricCard("Showtimes", showtimeCount, "Movie sessions managed by the server"));
        cards.add(metricCard("Orders", orderCount, "Confirmed paid ticket orders"));
        cards.add(metricCard("Active Locks", lockCount, "Seats currently protected from double booking"));

        JPanel actions = UiTheme.card();
        actions.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JButton refreshButton = new JButton("Refresh Monitor");
        JButton restoreButton = new JButton("Check Restore Snapshot");
        JButton cashierButton = new JButton("Open Cashier View");
        UiTheme.stylePrimaryButton(refreshButton);
        UiTheme.styleSecondaryButton(restoreButton);
        UiTheme.styleSecondaryButton(cashierButton);
        refreshButton.addActionListener(event -> refreshMonitor());
        restoreButton.addActionListener(event -> restoreCheck());
        cashierButton.addActionListener(event -> new CashierFrame(connection, user, clientId).setVisible(true));
        actions.add(refreshButton);
        actions.add(restoreButton);
        actions.add(cashierButton);
        actions.add(replicationStatus);

        root.add(cards, BorderLayout.NORTH);
        root.add(actions, BorderLayout.CENTER);
        return root;
    }

    private JPanel showtimeTab() {
        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBackground(UiTheme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel form = UiTheme.card();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        addField(form, gbc, 0, "Movie title", titleField);
        addField(form, gbc, 1, "Hall", hallField);
        addField(form, gbc, 2, "Start time", startField);
        addField(form, gbc, 3, "Price", priceField);
        addField(form, gbc, 4, "Rows", rowsField);
        addField(form, gbc, 5, "Seats per row", seatsField);
        JButton addButton = new JButton("Add Showtime");
        UiTheme.stylePrimaryButton(addButton);
        addButton.addActionListener(event -> addShowtime());
        gbc.gridx = 1;
        gbc.gridy = 6;
        form.add(addButton, gbc);

        UiTheme.styleLog(showtimeArea);
        JPanel list = UiTheme.card();
        list.setLayout(new BorderLayout(8, 8));
        list.add(UiTheme.section("Showtime Seat Status"), BorderLayout.NORTH);
        list.add(new JScrollPane(showtimeArea), BorderLayout.CENTER);

        root.add(form, BorderLayout.WEST);
        root.add(list, BorderLayout.CENTER);
        return root;
    }

    private JPanel replicationTab() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(UiTheme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        UiTheme.styleLog(replicationArea);
        root.add(new JScrollPane(replicationArea), BorderLayout.CENTER);
        return root;
    }

    private JPanel textTab(JTextArea area) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        UiTheme.styleLog(area);
        root.add(new JScrollPane(area), BorderLayout.CENTER);
        return root;
    }

    private JPanel metricCard(String label, JLabel value, String hint) {
        JPanel card = UiTheme.card();
        card.setLayout(new GridLayout(3, 1, 4, 4));
        card.add(UiTheme.muted(label));
        card.add(value);
        card.add(UiTheme.muted(hint));
        return card;
    }

    private void addField(JPanel form, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        form.add(UiTheme.muted(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(field, gbc);
    }

    private void refreshMonitor() {
        runAsync(() -> {
            Response response = connection.send(new Request(Command.GET_MONITOR).clientId(clientId));
            if (response.isSuccess()) {
                MonitorSnapshot snapshot = (MonitorSnapshot) response.getPayload();
                SwingUtilities.invokeLater(() -> render(snapshot));
            } else {
                append(replicationArea, response.getMessage());
            }
        });
    }

    private void render(MonitorSnapshot snapshot) {
        showtimeCount.setText(String.valueOf(snapshot.getShowtimeCount()));
        orderCount.setText(String.valueOf(snapshot.getOrderCount()));
        lockCount.setText(String.valueOf(snapshot.getActiveLockCount()));
        replicationStatus.setText("Last replication: " + snapshot.getLastReplicationMessage());

        showtimeArea.setText(String.join(System.lineSeparator(), snapshot.getShowtimeSummaries()));
        orderArea.setText(snapshot.getRecentOrders().isEmpty()
                ? "No confirmed orders yet."
                : String.join(System.lineSeparator(), snapshot.getRecentOrders()));
        schedulerArea.setText(snapshot.getSchedulerHistory().isEmpty()
                ? "No scheduled booking requests yet."
                : String.join(System.lineSeparator(), snapshot.getSchedulerHistory()));
        replicationArea.setText("Replica directory: " + snapshot.getReplicaDirectory()
                + System.lineSeparator()
                + "Last replication: " + snapshot.getLastReplicationMessage()
                + System.lineSeparator()
                + System.lineSeparator()
                + "The server writes transaction logs and snapshots after seat locks, bookings, and showtime changes.");
    }

    private void addShowtime() {
        Request request = new Request(Command.ADD_SHOWTIME)
                .clientId(clientId)
                .attribute("title", titleField.getText().trim())
                .attribute("hall", hallField.getText().trim())
                .attribute("start", startField.getText().trim())
                .attribute("price", priceField.getText().trim())
                .attribute("rows", rowsField.getText().trim())
                .attribute("seatsPerRow", seatsField.getText().trim());
        runAsync(() -> {
            Response response = connection.send(request);
            if (response.isSuccess()) {
                append(showtimeArea, response.getMessage());
                refreshMonitor();
            } else {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, response.getMessage(), "Cannot Add Showtime", JOptionPane.WARNING_MESSAGE));
            }
        });
    }

    private void restoreCheck() {
        runAsync(() -> {
            Response response = connection.send(new Request(Command.RESTORE_FROM_REPLICA).clientId(clientId));
            append(replicationArea, response.getMessage());
            refreshMonitor();
        });
    }

    private void append(JTextArea area, String message) {
        SwingUtilities.invokeLater(() -> area.append(message + System.lineSeparator()));
    }

    private void runAsync(ThrowingRunnable runnable) {
        new Thread(() -> {
            try {
                runnable.run();
            } catch (Exception e) {
                append(replicationArea, "Error: " + e.getMessage());
            }
        }).start();
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }
}
