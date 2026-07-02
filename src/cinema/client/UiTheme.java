package cinema.client;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;

public final class UiTheme {
    public static final Color INK = new Color(25, 31, 44);
    public static final Color MUTED = new Color(92, 101, 117);
    public static final Color BACKGROUND = new Color(245, 247, 250);
    public static final Color SURFACE = Color.WHITE;
    public static final Color LINE = new Color(220, 226, 235);
    public static final Color PRIMARY = new Color(28, 91, 188);
    public static final Color PRIMARY_DARK = new Color(19, 63, 132);
    public static final Color AVAILABLE = new Color(109, 196, 125);
    public static final Color SELECTED = new Color(74, 134, 232);
    public static final Color LOCKED = new Color(250, 190, 77);
    public static final Color SOLD = new Color(166, 174, 188);
    public static final Color DANGER = new Color(208, 70, 70);

    private UiTheme() {
    }

    public static void stylePrimaryButton(JButton button) {
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 13f));
        button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
    }

    public static void styleSecondaryButton(JButton button) {
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBackground(SURFACE);
        button.setForeground(PRIMARY_DARK);
        button.setBorder(BorderFactory.createCompoundBorder(lineBorder(), BorderFactory.createEmptyBorder(9, 14, 9, 14)));
    }

    public static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(lineBorder(), BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        return panel;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(INK);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 22f));
        return label;
    }

    public static JLabel section(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(INK);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 15f));
        return label;
    }

    public static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        return label;
    }

    public static void styleLog(JTextArea textArea) {
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setForeground(INK);
        textArea.setBackground(new Color(250, 252, 255));
        textArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    public static void applyBackground(Component component) {
        component.setBackground(BACKGROUND);
    }

    public static Border lineBorder() {
        return BorderFactory.createLineBorder(LINE);
    }
}

