package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import models.Account;
import models.UserSession;
import services.AccountService;
import utils.UITheme;
import utils.ValidationUtil;

/**
 * Displays live account balance and account summary retrieved directly from MySQL.
 */
public class BalanceFrame extends BaseBankFrame {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy hh:mm:ss a");

    private final UserSession session;
    private final AccountService accountService = new AccountService();

    private final JLabel balanceValueLabel = new JLabel();
    private final JLabel statusValueLabel = new JLabel();
    private final JLabel checkedAtLabel = new JLabel();

    public BalanceFrame(UserSession session) {
        super("Balance Enquiry", "Live Account Balance Enquiry", 650, 490);
        this.session = session;
        setHeaderRightText(session.getCustomer().getDisplayIdentity());

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(UITheme.BG_LIGHT);

        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(UITheme.CARD_WHITE);
        card.setBorder(UITheme.createCardBorder());

        JLabel title = new JLabel("Account Balance Details");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(UITheme.NAVY_DARK);

        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        addDetailRow(detailsPanel, gbc, 0, "Account Holder:", session.getCustomer().getFullName());
        addDetailRow(detailsPanel, gbc, 1, "Customer ID:", session.getCustomer().getCustomerId());
        addDetailRow(detailsPanel, gbc, 2, "Account Number:", session.getAccount().getAccountNumber());
        addDetailRow(detailsPanel, gbc, 3, "Account Type:", session.getAccount().getAccountType());

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0;
        JLabel statusKey = new JLabel("Account Status:");
        statusKey.setFont(UITheme.FONT_LABEL);
        statusKey.setForeground(UITheme.TEXT_MUTED);
        detailsPanel.add(statusKey, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        statusValueLabel.setFont(UITheme.FONT_LABEL);
        statusValueLabel.setForeground(UITheme.TEXT_PRIMARY);
        detailsPanel.add(statusValueLabel, gbc);

        // Highlighted Balance Box
        JPanel balanceBox = new JPanel(new BorderLayout(0, 6));
        balanceBox.setBackground(UITheme.TILE_BG);
        balanceBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.TILE_BORDER, 1),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));

        JLabel balCaption = new JLabel("Current Available Balance", JLabel.CENTER);
        balCaption.setFont(UITheme.FONT_LABEL);
        balCaption.setForeground(UITheme.TEXT_MUTED);

        balanceValueLabel.setHorizontalAlignment(JLabel.CENTER);
        balanceValueLabel.setFont(UITheme.FONT_AMOUNT_BIG);
        balanceValueLabel.setForeground(UITheme.SUCCESS_GREEN);

        checkedAtLabel.setHorizontalAlignment(JLabel.CENTER);
        checkedAtLabel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 11));
        checkedAtLabel.setForeground(UITheme.TEXT_MUTED);

        balanceBox.add(balCaption, BorderLayout.NORTH);
        balanceBox.add(balanceValueLabel, BorderLayout.CENTER);
        balanceBox.add(checkedAtLabel, BorderLayout.SOUTH);

        JPanel centerStack = new JPanel(new BorderLayout(0, 14));
        centerStack.setOpaque(false);
        centerStack.add(detailsPanel, BorderLayout.NORTH);
        centerStack.add(balanceBox, BorderLayout.CENTER);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionsPanel.setOpaque(false);

        JButton refreshBtn = UITheme.createSecondaryButton("Refresh Balance");
        JButton backBtn = UITheme.createPrimaryButton("Back to Dashboard");

        refreshBtn.addActionListener(e -> loadBalanceFromDatabase());
        backBtn.addActionListener(e -> navigateTo(new DashboardFrame(session)));

        actionsPanel.add(refreshBtn);
        actionsPanel.add(backBtn);

        card.add(title, BorderLayout.NORTH);
        card.add(centerStack, BorderLayout.CENTER);
        card.add(actionsPanel, BorderLayout.SOUTH);

        centerWrapper.add(card);
        getContentRoot().add(centerWrapper, BorderLayout.CENTER);

        loadBalanceFromDatabase();
    }

    private void loadBalanceFromDatabase() {
        try {
            Account fresh = accountService.getAccountByNumber(session.getAccount().getAccountNumber());
            session.getAccount().setBalance(fresh.getBalance());
            session.getAccount().setStatus(fresh.getStatus());

            balanceValueLabel.setText(ValidationUtil.formatCurrency(fresh.getBalance()));
            statusValueLabel.setText(fresh.getStatus());
            checkedAtLabel.setText("Retrieved from MySQL at " + LocalDateTime.now().format(TIME_FMT));
        } catch (SQLException ex) {
            handleDatabaseError(ex);
        }
    }

    private void addDetailRow(JPanel panel, GridBagConstraints gbc, int row, String key, String value) {
        JLabel keyLabel = new JLabel(key);
        keyLabel.setFont(UITheme.FONT_LABEL);
        keyLabel.setForeground(UITheme.TEXT_MUTED);

        JLabel valLabel = new JLabel(value);
        valLabel.setFont(UITheme.FONT_BODY);
        valLabel.setForeground(UITheme.TEXT_PRIMARY);

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        panel.add(keyLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(valLabel, gbc);
    }
}

