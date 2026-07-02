package cinema.client;

import cinema.common.Command;
import cinema.common.MonitorSnapshot;
import cinema.common.Request;
import cinema.common.Response;
import cinema.common.User;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

public class AdminDashboardFrame extends JFrame {
    private final CinemaClientConnection connection;
    private final User user;
    private final String clientId;
    private final JTextArea monitorArea = new JTextArea();

    public AdminDashboardFrame(CinemaClientConnection connection, User user, String clientId) {
        super(user.getRole() + " Dashboard - " + user.getUsername());
        this.connection = connection;
        this.user = user;
        this.clientId = clientId;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(820, 560);
        setLocationRelativeTo(null);
        buildUi();
        refreshMonitor();
        new Timer(4000, event -> refreshMonitor()).start();
    }

    private void buildUi() {
        monitorArea.setEditable(false);
        JButton refreshButton = new JButton("Refresh Monitor");
        JButton restoreButton = new JButton("Check Restore Snapshot");
        JButton cashierButton = new JButton("Open Cashier View");

        refreshButton.addActionListener(event -> refreshMonitor());
        restoreButton.addActionListener(event -> restoreCheck());
        cashierButton.addActionListener(event -> new CashierFrame(connection, user, clientId).setVisible(true));

        JPanel top = new JPanel(new BorderLayout());
        top.add(new JLabel("Server Monitor: locks, scheduling history, orders, replication status"), BorderLayout.NORTH);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(refreshButton);
        buttons.add(restoreButton);
        buttons.add(cashierButton);
        top.add(buttons, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(monitorArea), BorderLayout.CENTER);
    }

    private void refreshMonitor() {
        runAsync(() -> {
            Response response = connection.send(new Request(Command.GET_MONITOR).clientId(clientId));
            if (response.isSuccess()) {
                MonitorSnapshot snapshot = (MonitorSnapshot) response.getPayload();
                SwingUtilities.invokeLater(() -> monitorArea.setText(format(snapshot)));
            } else {
                append(response.getMessage());
            }
        });
    }

    private void restoreCheck() {
        runAsync(() -> {
            Response response = connection.send(new Request(Command.RESTORE_FROM_REPLICA).clientId(clientId));
            append(response.getMessage());
            refreshMonitor();
        });
    }

    private String format(MonitorSnapshot snapshot) {
        StringBuilder builder = new StringBuilder();
        builder.append("Logged in as: ").append(user.getUsername()).append(" / ").append(user.getRole()).append(System.lineSeparator());
        builder.append("Showtimes: ").append(snapshot.getShowtimeCount()).append(System.lineSeparator());
        builder.append("Orders: ").append(snapshot.getOrderCount()).append(System.lineSeparator());
        builder.append("Active locks: ").append(snapshot.getActiveLockCount()).append(System.lineSeparator());
        builder.append("Replica directory: ").append(snapshot.getReplicaDirectory()).append(System.lineSeparator());
        builder.append("Last replication: ").append(snapshot.getLastReplicationMessage()).append(System.lineSeparator());
        builder.append(System.lineSeparator()).append("Scheduling History").append(System.lineSeparator());
        for (String line : snapshot.getSchedulerHistory()) {
            builder.append(" - ").append(line).append(System.lineSeparator());
        }
        builder.append(System.lineSeparator()).append("Recent Orders").append(System.lineSeparator());
        for (String line : snapshot.getRecentOrders()) {
            builder.append(" - ").append(line).append(System.lineSeparator());
        }
        return builder.toString();
    }

    private void append(String message) {
        SwingUtilities.invokeLater(() -> monitorArea.append(message + System.lineSeparator()));
    }

    private void runAsync(ThrowingRunnable runnable) {
        new Thread(() -> {
            try {
                runnable.run();
            } catch (Exception e) {
                append("Error: " + e.getMessage());
            }
        }).start();
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }
}

