package cinema.client;

import cinema.common.Command;
import cinema.common.Request;
import cinema.common.Response;
import cinema.common.User;
import cinema.common.UserRole;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.UUID;

public class LoginFrame extends JFrame {
    private final JTextField hostField = new JTextField("localhost");
    private final JTextField portField = new JTextField("5050");
    private final JTextField usernameField = new JTextField("cashier1");
    private final JPasswordField passwordField = new JPasswordField("123456");

    public LoginFrame(String host, int port) {
        super("Login");
        hostField.setText(host);
        portField.setText(String.valueOf(port));
        setSize(380, 260);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Server Host"));
        form.add(hostField);
        form.add(new JLabel("Server Port"));
        form.add(portField);
        form.add(new JLabel("Username"));
        form.add(usernameField);
        form.add(new JLabel("Password"));
        form.add(passwordField);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(event -> login());

        add(form, BorderLayout.CENTER);
        add(loginButton, BorderLayout.SOUTH);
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

