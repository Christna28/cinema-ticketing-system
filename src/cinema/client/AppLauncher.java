package cinema.client;

import cinema.server.CinemaServer;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class AppLauncher {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("server")) {
            try {
                new CinemaServer(5050).start();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return;
        }
        SwingUtilities.invokeLater(AppLauncher::showLauncher);
    }

    private static void showLauncher() {
        JFrame frame = new JFrame("StarLite Mini Cinema");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(420, 220);
        frame.setLocationRelativeTo(null);

        JLabel title = new JLabel("StarLite Mini Cinema Ticketing System", JLabel.CENTER);
        JButton loginButton = new JButton("Open Client Login");
        JButton hintButton = new JButton("Demo Accounts");

        loginButton.addActionListener(event -> new LoginFrame("localhost", 5050).setVisible(true));
        hintButton.addActionListener(event -> JOptionPane.showMessageDialog(frame,
                "cashier1 / 123456\ncashier2 / 123456\nadmin / admin123\nmanager / manager123",
                "Demo Accounts",
                JOptionPane.INFORMATION_MESSAGE));

        JPanel buttons = new JPanel(new GridLayout(2, 1, 8, 8));
        buttons.add(loginButton);
        buttons.add(hintButton);

        frame.add(title, BorderLayout.NORTH);
        frame.add(buttons, BorderLayout.CENTER);
        frame.setVisible(true);
    }
}

