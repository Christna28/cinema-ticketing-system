package cinema.client;

import cinema.common.Command;
import cinema.common.Request;
import cinema.common.Response;
import cinema.common.User;
import cinema.common.UserRole;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.UUID;

public class LoginFrame extends JFrame {
    private final JTextField hostField = new JTextField("localhost", 14);
    private final JTextField portField = new JTextField("5050", 6);
    private final JComboBox<String> accountBox = new JComboBox<>(new String[]{
            "cashier1 / 123456",
            "cashier2 / 123456",
            "admin / admin123",
            "manager / manager123"
    });
    private final JTextField usernameField = new JTextField("cashier1", 16);
    private final JPasswordField passwordField = new JPasswordField("123456", 16);

    public LoginFrame(String host, int port) {
        super("StarLite Mini Cinema - Login");
        hostField.setText(host);
        portField.setText(String.valueOf(port));
        setSize(620, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BACKGROUND);
        buildUi();
    }

    private void buildUi() {
        JPanel hero = new JPanel(new BorderLayout(8, 8));
        hero.setBackground(UiTheme.PRIMARY_DARK);
        hero.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        JLabel title = new JLabel("StarLite Mini Cinema");
        title.setForeground(java.awt.Color.WHITE);
        title.setFont(title.getFont().deriveFont(java.awt.Font.BOLD, 28f));
        JLabel subtitle = new JLabel("Distributed ticketing, seat locking, scheduling and replication demo");
        subtitle.setForeground(new java.awt.Color(220, 230, 246));
        hero.add(title, BorderLayout.NORTH);
        hero.add(subtitle, BorderLayout.SOUTH);

        JPanel form = UiTheme.card();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Demo account", accountBox);
        addRow(form, gbc, 1, "Username", usernameField);
        addRow(form, gbc, 2, "Password", passwordField);

        JPanel serverPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        serverPanel.setOpaque(false);
        serverPanel.add(hostField);
        serverPanel.add(new JLabel(":"));
        serverPanel.add(portField);
        addRow(form, gbc, 3, "Server", serverPanel);

        JButton loginButton = new JButton("Login");
        UiTheme.stylePrimaryButton(loginButton);
        loginButton.addActionListener(event -> login());

        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.weightx = 1;
        form.add(loginButton, gbc);

        accountBox.addActionListener(event -> fillAccount());

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        center.add(form, BorderLayout.CENTER);

        add(hero, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String label, java.awt.Component component) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        form.add(UiTheme.muted(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(component, gbc);
    }

    private void fillAccount() {
        String selected = (String) accountBox.getSelectedItem();
        if (selected == null || !selected.contains("/")) {
            return;
        }
        String[] parts = selected.split("/");
        usernameField.setText(parts[0].trim());
        passwordField.setText(parts[1].trim());
    }

    private void login() {
        try {
            CinemaClientConnection connection = connection();
            Response response = connection.send(new Request(Command.LOGIN)
                    .username(usernameField.getText().trim())
                    .password(new String(passwordField.getPassword())));
            if (!response.isSuccess()) {
                JOptionPane.showMessageDialog(this, response.getMessage(), "Login Failed", JOptionPane.WARNING_MESSAGE);
                return;
            }
            User user = (User) response.getPayload();
            String clientId = user.getUsername() + "-" + UUID.randomUUID().toString().substring(0, 6);
            if (user.getRole() == UserRole.CASHIER) {
                new CashierFrame(connection, user, clientId).setVisible(true);
            } else {
                new AdminDashboardFrame(connection, user, clientId).setVisible(true);
            }
            dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Cannot connect to server: " + e.getMessage(), "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private CinemaClientConnection connection() {
        return new CinemaClientConnection(hostField.getText().trim(), Integer.parseInt(portField.getText().trim()));
    }
}

