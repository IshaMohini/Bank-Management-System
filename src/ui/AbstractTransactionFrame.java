package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import models.Transaction;
import models.UserSession;
import services.AccountService;
import services.TransactionService;
import utils.UITheme;
import utils.ValidationUtil;

/**
 * Shared abstract frame for Deposit and Withdrawal screens to avoid layout duplication.
 * Demonstrates OOP Inheritance & Template Method pattern in the UI layer.
 */
public abstract class AbstractTransactionFrame extends BaseBankFrame {

    protected final UserSession session;
    protected final AccountService accountService = new AccountService();
    protected final TransactionService transactionService = new TransactionService();

    private final JLabel balanceValueLabel;
    private final JTextField amountField;
    private final JTextField remarksField;

    protected AbstractTransactionFrame(UserSession session, String windowTitle,
                                       String screenHeading, String cardHeading,
                                       String submitButtonLabel, boolean isDeposit) {
        super(windowTitle, screenHeading, 680, 520);
        this.session = session;
        setHeaderRightText(session.getCustomer().getDisplayIdentity());

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(UITheme.BG_LIGHT);

        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(UITheme.CARD_WHITE);
        card.setBorder(UITheme.createCardBorder());

        // Top Card Title + Live Balance Info
        JPanel topPanel = new JPanel(new BorderLayout(0, 8));
        topPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(cardHeading);
        titleLabel.setFont(UITheme.FONT_HEADING);
        titleLabel.setForeground(UITheme.NAVY_DARK);

        JPanel infoBanner = new JPanel(new BorderLayout());
        infoBanner.setBackground(UITheme.TILE_BG);
        infoBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.TILE_BORDER, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JLabel acctLabel = new JLabel("Account: " + session.getAccount().getAccountNumber()
                + " (" + session.getAccount().getAccountType() + ")");
        acctLabel.setFont(UITheme.FONT_LABEL);
        acctLabel.setForeground(UITheme.TEXT_PRIMARY);

        balanceValueLabel = new JLabel("Balance: " + ValidationUtil.formatCurrency(session.getAccount().getBalance()));
        balanceValueLabel.setFont(UITheme.FONT_LABEL);
        balanceValueLabel.setForeground(UITheme.SUCCESS_GREEN);

        infoBanner.add(acctLabel, BorderLayout.WEST);
        infoBanner.add(balanceValueLabel, BorderLayout.EAST);

        topPanel.add(titleLabel, BorderLayout.NORTH);
        topPanel.add(infoBanner, BorderLayout.SOUTH);

        // Form Fields + Quick Amount Presets
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 4, 8, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel quickLabel = new JLabel("Quick Amounts:");
        quickLabel.setFont(UITheme.FONT_LABEL);
        quickLabel.setForeground(UITheme.TEXT_MUTED);

        JPanel presetPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        presetPanel.setOpaque(false);
        String[] presets = {"500", "1000", "2000", "5000"};
        amountField = UITheme.createTextField(20);
        for (String preset : presets) {
            JButton presetBtn = UITheme.createSecondaryButton("Rs. " + preset);
            presetBtn.addActionListener(e -> amountField.setText(preset + ".00"));
            presetPanel.add(presetBtn);
        }

        JLabel amountLabel = new JLabel("Amount (Rs.) *:");
        amountLabel.setFont(UITheme.FONT_LABEL);
        amountLabel.setForeground(UITheme.TEXT_PRIMARY);

        JLabel remarksLabel = new JLabel("Remarks (Optional):");
        remarksLabel.setFont(UITheme.FONT_LABEL);
        remarksLabel.setForeground(UITheme.TEXT_PRIMARY);

        remarksField = UITheme.createTextField(20);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        formPanel.add(quickLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(presetPanel, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        formPanel.add(amountLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(amountField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        formPanel.add(remarksLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(remarksField, gbc);

        // Actions
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionsPanel.setOpaque(false);

        JButton backBtn = UITheme.createSecondaryButton("Back to Dashboard");
        JButton submitBtn = isDeposit
                ? UITheme.createSuccessButton(submitButtonLabel)
                : UITheme.createDangerButton(submitButtonLabel);

        backBtn.addActionListener(e -> navigateTo(new DashboardFrame(session)));
        submitBtn.addActionListener(e -> handleSubmit());

        actionsPanel.add(backBtn);
        actionsPanel.add(submitBtn);

        card.add(topPanel, BorderLayout.NORTH);
        card.add(formPanel, BorderLayout.CENTER);
        card.add(actionsPanel, BorderLayout.SOUTH);

        centerWrapper.add(card);
        getContentRoot().add(centerWrapper, BorderLayout.CENTER);
        getRootPane().setDefaultButton(submitBtn);

        refreshLiveBalance();
    }

    protected abstract Transaction executeTransaction(BigDecimal amount, String remarks) throws SQLException;

    protected abstract String getReceiptHeader();

    private void handleSubmit() {
        BigDecimal amount;
        try {
            amount = ValidationUtil.parsePositiveAmount(amountField.getText());
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
            amountField.requestFocusInWindow();
            return;
        }

        String remarks = remarksField.getText().trim();

        try {
            Transaction txn = executeTransaction(amount, remarks);
            session.getAccount().setBalance(txn.getBalanceAfter());
            balanceValueLabel.setText("Balance: " + ValidationUtil.formatCurrency(txn.getBalanceAfter()));

            String receipt = getReceiptHeader() + "\n\n"
                    + "Reference No   : " + txn.getReferenceNo() + "\n"
                    + "Account Number : " + txn.getAccountNumber() + "\n"
                    + "Type           : " + txn.getTransactionType() + "\n"
                    + "Amount         : " + ValidationUtil.formatCurrency(txn.getAmount()) + "\n"
                    + "Updated Balance: " + ValidationUtil.formatCurrency(txn.getBalanceAfter()) + "\n"
                    + "Remarks        : " + txn.getDescription();

            showSuccess(receipt);
            amountField.setText("");
            remarksField.setText("");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            handleDatabaseError(ex);
        }
    }

    private void refreshLiveBalance() {
        try {
            BigDecimal liveBalance = accountService.getCurrentBalance(session.getAccount().getAccountNumber());
            session.getAccount().setBalance(liveBalance);
            balanceValueLabel.setText("Balance: " + ValidationUtil.formatCurrency(liveBalance));
        } catch (SQLException ex) {
            handleDatabaseError(ex);
        }
    }
}

