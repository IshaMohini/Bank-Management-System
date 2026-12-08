package utils;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.Border;

/**
 * Centralized Swing/AWT visual theme constants and component factories.
 * Gives all application screens a consistent, traditional desktop banking look.
 */
public final class UITheme {

    // Traditional Institutional Banking Color Palette
    public static final Color NAVY_DARK     = new Color(13, 38, 70);
    public static final Color NAVY_PRIMARY  = new Color(22, 62, 112);
    public static final Color STEEL_BLUE    = new Color(36, 98, 168);
    public static final Color BG_LIGHT      = new Color(240, 244, 248);
    public static final Color CARD_WHITE    = Color.WHITE;
    public static final Color BORDER_GRAY   = new Color(203, 213, 225);
    public static final Color TEXT_PRIMARY  = new Color(24, 34, 48);
    public static final Color TEXT_MUTED    = new Color(92, 107, 125);
    public static final Color SUCCESS_GREEN = new Color(22, 121, 72);
    public static final Color DANGER_RED    = new Color(176, 42, 55);
    public static final Color TILE_BG       = new Color(248, 250, 252);
    public static final Color TILE_BORDER   = new Color(191, 206, 224);

    // Typography
    public static final Font FONT_BANK_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_HEADING    = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font FONT_LABEL      = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_INPUT      = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BUTTON     = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_AMOUNT_BIG = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_MONO       = new Font("Consolas", Font.PLAIN, 13);

    private static final Border FIELD_BORDER = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_GRAY, 1),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)
    );

    private UITheme() {
        // Utility class
    }

    public static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1),
                BorderFactory.createEmptyBorder(20, 24, 20, 24)
        );
    }

    public static JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(FONT_INPUT);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setBorder(FIELD_BORDER);
        return field;
    }

    public static JPasswordField createPasswordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        field.setFont(FONT_INPUT);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setBorder(FIELD_BORDER);
        return field;
    }

    public static JButton createPrimaryButton(String text) {
        return buildButton(text, NAVY_PRIMARY, Color.WHITE);
    }

    public static JButton createSuccessButton(String text) {
        return buildButton(text, SUCCESS_GREEN, Color.WHITE);
    }

    public static JButton createDangerButton(String text) {
        return buildButton(text, DANGER_RED, Color.WHITE);
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BUTTON);
        btn.setForeground(NAVY_DARK);
        btn.setBackground(new Color(226, 232, 240));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1),
                BorderFactory.createEmptyBorder(9, 18, 9, 18)
        ));
        return btn;
    }

    public static JButton createDashboardTile(String title, String subtitle) {
        JButton tile = new JButton();
        tile.setLayout(new java.awt.GridLayout(2, 1, 0, 4));
        tile.setBackground(TILE_BG);
        tile.setFocusPainted(false);
        tile.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tile.setPreferredSize(new Dimension(215, 84));
        tile.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TILE_BORDER, 1),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        javax.swing.JLabel titleLabel = new javax.swing.JLabel(title, javax.swing.SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(NAVY_DARK);

        javax.swing.JLabel subLabel = new javax.swing.JLabel(subtitle, javax.swing.SwingConstants.CENTER);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subLabel.setForeground(TEXT_MUTED);

        tile.add(titleLabel);
        tile.add(subLabel);
        return tile;
    }

    private static JButton buildButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BUTTON);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return btn;
    }
}
