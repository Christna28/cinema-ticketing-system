package cinema.client;

import cinema.server.CinemaServer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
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
        frame.setSize(560, 340);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(UiTheme.BACKGROUND);

        JPanel hero = new JPanel(new BorderLayout(8, 8));
        hero.setBackground(UiTheme.PRIMARY_DARK);
        hero.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        JLabel title = new JLabel("StarLite Mini Cinema");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(java.awt.Font.BOLD, 28f));
        JLabel subtitle = new JLabel("Client-server ticketing with locking, scheduling and replication");
        subtitle.setForeground(new Color(220, 230, 246));
        hero.add(title, BorderLayout.NORTH);
        hero.add(subtitle, BorderLayout.SOUTH);

        JButton loginButton = new JButton("Open Client Login");
        JButton accountsButton = new JButton("Demo Accounts");
        UiTheme.stylePrimaryButton(loginButton);
        UiTheme.styleSecondaryButton(accountsButton);

        loginButton.addActionListener(event -> new LoginFrame("localhost", 5050).setVisible(true));
        accountsButton.addActionListener(event -> JOptionPane.showMessageDialog(frame,
                "cashier1 / 123456\ncashier2 / 123456\nadmin / admin123\nmanager / manager123",
                "Demo Accounts",
                JOptionPane.INFORMATION_MESSAGE));

        JPanel buttons = UiTheme.card();
        buttons.setLayout(new GridLayout(2, 1, 10, 10));
        buttons.add(loginButton);
        buttons.add(accountsButton);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        body.add(buttons, BorderLayout.CENTER);

        frame.add(hero, BorderLayout.NORTH);
        frame.add(body, BorderLayout.CENTER);
        frame.setVisible(true);
    }
}

