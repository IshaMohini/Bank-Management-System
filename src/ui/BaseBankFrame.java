package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import utils.UITheme;

/**
 * Abstract base JFrame for all screens in the Bank Management System.
 * Provides consistent header, footer, navigation, and dialog helpers.
 */
public abstract class BaseBankFrame extends JFrame {

    private final JPanel contentRoot;
    private final JLabel headerRightLabel;

    protected BaseBankFrame(String windowTitle, String screenHeading, int width, int height) {
        super("National Trust Bank - " + windowTitle);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(Math.min(width, 680), Math.min(height, 480)));
        setSize(width, height);
        setLocationRelativeTo(null);

        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(UITheme.BG_LIGHT);

        // Top Institutional Header Banner
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.NAVY_DARK);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));

        JPanel titleStack = new JPanel(new BorderLayout(0, 3));
        titleStack.setOpaque(false);

        JLabel bankNameLabel = new JLabel("NATIONAL TRUST BANK");
        bankNameLabel.setFont(UITheme.FONT_BANK_TITLE);
        bankNameLabel.setForeground(java.awt.Color.WHITE);

        JLabel screenLabel = new JLabel(screenHeading);
        screenLabel.setFont(UITheme.FONT_SUBTITLE);
        screenLabel.setForeground(new java.awt.Color(196, 214, 236));

        titleStack.add(bankNameLabel, BorderLayout.NORTH);
        titleStack.add(screenLabel, BorderLayout.SOUTH);

        headerRightLabel = new JLabel("", SwingConstants.RIGHT);
        headerRightLabel.setFont(UITheme.FONT_BODY);
        headerRightLabel.setForeground(new java.awt.Color(219, 234, 254));

        headerPanel.add(titleStack, BorderLayout.WEST);
        headerPanel.add(headerRightLabel, BorderLayout.EAST);

        // Center Content Area
        contentRoot = new JPanel(new BorderLayout());
        contentRoot.setBackground(UITheme.BG_LIGHT);
        contentRoot.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        // Bottom Footer Bar
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(new java.awt.Color(226, 232, 240));
        footerPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_GRAY));
        JLabel footerLabel = new JLabel("National Trust Bank Desktop ATM & Banking System  |  Secured via JDBC & MySQL");
        footerLabel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 11));
        footerLabel.setForeground(UITheme.TEXT_MUTED);
        footerPanel.add(footerLabel);

        mainContainer.add(headerPanel, BorderLayout.NORTH);
        mainContainer.add(contentRoot, BorderLayout.CENTER);
        mainContainer.add(footerPanel, BorderLayout.SOUTH);

        setContentPane(mainContainer);
    }

    protected JPanel getContentRoot() {
        return contentRoot;
    }

    protected void setHeaderRightText(String text) {
        headerRightLabel.setText(text == null ? "" : text);
    }

    protected void navigateTo(JFrame targetFrame) {
        targetFrame.setVisible(true);
        dispose();
    }

    protected void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    protected void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    protected void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Notice", JOptionPane.WARNING_MESSAGE);
    }

    protected boolean confirmAction(String message, String title) {
        int choice = JOptionPane.showConfirmDialog(
                this,
                message,
                title,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        return choice == JOptionPane.YES_OPTION;
    }

    protected void handleDatabaseError(SQLException ex) {
        String msg = ex.getMessage() != null ? ex.getMessage() : "Unknown database error.";
        showError("Database Error:\n" + msg
                + "\n\nPlease verify that MySQL is running, bank_management_db is imported,\n"
                + "and db.properties contains the correct username and password.");
    }
}

