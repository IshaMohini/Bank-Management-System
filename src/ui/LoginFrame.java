package ui;

import database.DatabaseConnection;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import models.UserSession;
import services.AuthenticationService;
import utils.UITheme;

/**
 * Customer login screen supporting authentication by Customer ID or Account Number + PIN.
 */
public class LoginFrame extends BaseBankFrame {

    private final AuthenticationService authService = new AuthenticationService();
    private final JTextField identifierField;
    private final JPasswordField pinField;
    private final JCheckBox showPinCheck;

    public LoginFrame() {
        this("");
    }

    public LoginFrame(String prefillIdentifier) {
        super("Customer Login", "ATM & Customer Banking Portal", 640, 510);

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(UITheme.BG_LIGHT);

        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(UITheme.CARD_WHITE);
        card.setBorder(UITheme.createCardBorder());

        // Card Heading
        JPanel headingPanel = new JPanel(new BorderLayout(0, 4));
        headingPanel.setOpaque(false);
        JLabel title = new JLabel("Customer Sign In");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(UITheme.NAVY_DARK);

        JLabel subtitle = new JLabel("Enter your Customer ID (e.g. CUST1001) or Account Number (e.g. ACC1000001) and PIN.");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.TEXT_MUTED);
        headingPanel.add(title, BorderLayout.NORTH);
        headingPanel.add(subtitle, BorderLayout.SOUTH);

        // Form Fields
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 4, 8, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel idLabel = new JLabel("Customer ID / Account No:");
        idLabel.setFont(UITheme.FONT_LABEL);
        idLabel.setForeground(UITheme.TEXT_PRIMARY);

        identifierField = UITheme.createTextField(22);
        if (prefillIdentifier != null && !prefillIdentifier.isEmpty()) {
            identifierField.setText(prefillIdentifier);
        }

        JLabel pinLabel = new JLabel("ATM / Banking PIN:");
        pinLabel.setFont(UITheme.FONT_LABEL);
        pinLabel.setForeground(UITheme.TEXT_PRIMARY);

        pinField = UITheme.createPasswordField(22);
        char defaultEcho = pinField.getEchoChar();

        showPinCheck = new JCheckBox("Show PIN");
        showPinCheck.setOpaque(false);
        showPinCheck.setFont(UITheme.FONT_BODY);
        showPinCheck.setForeground(UITheme.TEXT_MUTED);
        showPinCheck.addActionListener(e ->
                pinField.setEchoChar(showPinCheck.isSelected() ? (char) 0 : defaultEcho)
        );

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        formPanel.add(idLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(identifierField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        formPanel.add(pinLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(pinField, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 4, 4, 4);
        formPanel.add(showPinCheck, gbc);

        // Buttons Row
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionsPanel.setOpaque(false);
        actionsPanel.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        JButton dbConfigBtn = UITheme.createSecondaryButton("DB Settings");
        JButton registerBtn = UITheme.createSecondaryButton("Open New Account");
        JButton loginBtn = UITheme.createPrimaryButton("Login");

        dbConfigBtn.addActionListener(e -> openDatabaseSettingsDialog());
        registerBtn.addActionListener(e -> navigateTo(new RegistrationFrame()));
        loginBtn.addActionListener(e -> performLogin());

        actionsPanel.add(dbConfigBtn);
        actionsPanel.add(registerBtn);
        actionsPanel.add(loginBtn);

        card.add(headingPanel, BorderLayout.NORTH);
        card.add(formPanel, BorderLayout.CENTER);
        card.add(actionsPanel, BorderLayout.SOUTH);

        centerWrapper.add(card);
        getContentRoot().add(centerWrapper, BorderLayout.CENTER);
        getRootPane().setDefaultButton(loginBtn);
    }

    private void performLogin() {
        String identifier = identifierField.getText();
        String pin = new String(pinField.getPassword());

        try {
            UserSession session = authService.login(identifier, pin);
            navigateTo(new DashboardFrame(session));
        } catch (IllegalArgumentException | SecurityException ex) {
            showWarning(ex.getMessage());
            pinField.setText("");
            pinField.requestFocusInWindow();
        } catch (SQLException ex) {
            handleDatabaseError(ex);
        }
    }

    private void openDatabaseSettingsDialog() {
        JTextField urlField = UITheme.createTextField(28);
        urlField.setText(DatabaseConnection.getDbUrl());

        JTextField userField = UITheme.createTextField(28);
        userField.setText(DatabaseConnection.getDbUsername());

        JPasswordField passField = UITheme.createPasswordField(28);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("JDBC URL:"), gbc);
        gbc.gridx = 1;
        panel.add(urlField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("MySQL Username:"), gbc);
        gbc.gridx = 1;
        panel.add(userField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("MySQL Password:"), gbc);
        gbc.gridx = 1;
        panel.add(passField, gbc);

        int option = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Configure MySQL Connection (db.properties)",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (option == JOptionPane.OK_OPTION) {
            try {
                DatabaseConnection.saveConfiguration(
                        urlField.getText(),
                        userField.getText(),
                        new String(passField.getPassword())
                );
                DatabaseConnection.testConnection();
                showSuccess("Database configuration saved and connection verified successfully!");
            } catch (IOException ex) {
                showError("Failed to save db.properties: " + ex.getMessage());
            } catch (SQLException ex) {
                handleDatabaseError(ex);
            }
        }
    }
}

