package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import models.UserSession;
import services.AuthenticationService;
import utils.UITheme;

/**
 * Screen allowing authenticated customers to verify their old PIN and set a new PIN.
 */
public class ChangePinFrame extends BaseBankFrame {

    private final UserSession session;
    private final AuthenticationService authService = new AuthenticationService();

    private final JPasswordField oldPinField = UITheme.createPasswordField(20);
    private final JPasswordField newPinField = UITheme.createPasswordField(20);
    private final JPasswordField confirmPinField = UITheme.createPasswordField(20);

    public ChangePinFrame(UserSession session) {
        super("Change PIN", "Security PIN Management", 620, 490);
        this.session = session;
        setHeaderRightText(session.getCustomer().getDisplayIdentity());

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(UITheme.BG_LIGHT);

        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(UITheme.CARD_WHITE);
        card.setBorder(UITheme.createCardBorder());

        JLabel title = new JLabel("Change Your Banking PIN");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(UITheme.NAVY_DARK);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 4, 8, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        addRow(formPanel, gbc, 0, "Current PIN *:", oldPinField);
        addRow(formPanel, gbc, 1, "New PIN (4-6 digits) *:", newPinField);
        addRow(formPanel, gbc, 2, "Confirm New PIN *:", confirmPinField);

        char defaultEcho = oldPinField.getEchoChar();
        JCheckBox showPinsCheck = new JCheckBox("Show PINs");
        showPinsCheck.setOpaque(false);
        showPinsCheck.setFont(UITheme.FONT_BODY);
        showPinsCheck.setForeground(UITheme.TEXT_MUTED);
        showPinsCheck.addActionListener(e -> {
            char echo = showPinsCheck.isSelected() ? (char) 0 : defaultEcho;
            oldPinField.setEchoChar(echo);
            newPinField.setEchoChar(echo);
            confirmPinField.setEchoChar(echo);
        });

        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.insets = new Insets(2, 4, 4, 4);
        formPanel.add(showPinsCheck, gbc);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionsPanel.setOpaque(false);

        JButton backBtn = UITheme.createSecondaryButton("Back to Dashboard");
        JButton updateBtn = UITheme.createPrimaryButton("Update PIN");

        backBtn.addActionListener(e -> navigateTo(new DashboardFrame(session)));
        updateBtn.addActionListener(e -> handlePinChange());

        actionsPanel.add(backBtn);
        actionsPanel.add(updateBtn);

        card.add(title, BorderLayout.NORTH);
        card.add(formPanel, BorderLayout.CENTER);
        card.add(actionsPanel, BorderLayout.SOUTH);

        centerWrapper.add(card);
        getContentRoot().add(centerWrapper, BorderLayout.CENTER);
        getRootPane().setDefaultButton(updateBtn);
    }

    private void handlePinChange() {
        String oldPin = new String(oldPinField.getPassword());
        String newPin = new String(newPinField.getPassword());
        String confirmPin = new String(confirmPinField.getPassword());

        try {
            authService.changePin(session.getCustomer().getCustomerId(), oldPin, newPin, confirmPin);
            showSuccess("Your PIN has been updated securely.\nPlease use your new PIN for future logins.");
            navigateTo(new DashboardFrame(session));
        } catch (IllegalArgumentException | SecurityException | IllegalStateException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            handleDatabaseError(ex);
        }
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JPasswordField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(UITheme.FONT_LABEL);
        label.setForeground(UITheme.TEXT_PRIMARY);

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        panel.add(label, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(field, gbc);
    }
}

