package ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import models.Account;
import models.UserSession;
import services.AccountService;
import utils.UITheme;
import utils.ValidationUtil;

/**
 * Main ATM / Banking Dashboard displayed after successful customer login.
 */
public class DashboardFrame extends BaseBankFrame {

    private final UserSession session;
    private final AccountService accountService = new AccountService();
    private final JLabel balanceValueLabel;

    public DashboardFrame(UserSession session) {
        super("Banking Dashboard", "Customer Self-Service Banking Dashboard", 780, 560);
        this.session = session;

        setHeaderRightText(session.getCustomer().getDisplayIdentity());

        // Account Summary Banner
        JPanel summaryCard = new JPanel(new BorderLayout(16, 8));
        summaryCard.setBackground(UITheme.CARD_WHITE);
        summaryCard.setBorder(UITheme.createCardBorder());

        JPanel leftInfo = new JPanel(new GridLayout(3, 1, 0, 4));
        leftInfo.setOpaque(false);

        JLabel welcomeLabel = new JLabel("Welcome, " + session.getCustomer().getFullName());
        welcomeLabel.setFont(UITheme.FONT_HEADING);
        welcomeLabel.setForeground(UITheme.NAVY_DARK);

        JLabel acctMetaLabel = new JLabel(
                "Account No: " + session.getAccount().getAccountNumber()
                        + "   |   Type: " + session.getAccount().getAccountType()
                        + "   |   Status: " + session.getAccount().getStatus()
        );
        acctMetaLabel.setFont(UITheme.FONT_BODY);
        acctMetaLabel.setForeground(UITheme.TEXT_MUTED);

        JLabel contactLabel = new JLabel(
                "Customer ID: " + session.getCustomer().getCustomerId()
                        + "   |   Email: " + session.getCustomer().getEmail()
        );
        contactLabel.setFont(UITheme.FONT_BODY);
        contactLabel.setForeground(UITheme.TEXT_MUTED);

        leftInfo.add(welcomeLabel);
        leftInfo.add(acctMetaLabel);
        leftInfo.add(contactLabel);

        JPanel rightBalance = new JPanel(new GridLayout(2, 1, 0, 2));
        rightBalance.setOpaque(false);

        JLabel balTitle = new JLabel("Available Balance", JLabel.RIGHT);
        balTitle.setFont(UITheme.FONT_LABEL);
        balTitle.setForeground(UITheme.TEXT_MUTED);

        balanceValueLabel = new JLabel(
                ValidationUtil.formatCurrency(session.getAccount().getBalance()),
                JLabel.RIGHT
        );
        balanceValueLabel.setFont(UITheme.FONT_AMOUNT_BIG);
        balanceValueLabel.setForeground(UITheme.SUCCESS_GREEN);

        rightBalance.add(balTitle);
        rightBalance.add(balanceValueLabel);

        summaryCard.add(leftInfo, BorderLayout.CENTER);
        summaryCard.add(rightBalance, BorderLayout.EAST);

        // 6 ATM / Banking Action Tiles
        JPanel actionsCard = new JPanel(new BorderLayout(0, 14));
        actionsCard.setBackground(UITheme.CARD_WHITE);
        actionsCard.setBorder(UITheme.createCardBorder());

        JLabel selectServiceLabel = new JLabel("Select a Banking Service");
        selectServiceLabel.setFont(UITheme.FONT_HEADING);
        selectServiceLabel.setForeground(UITheme.NAVY_DARK);

        JPanel gridPanel = new JPanel(new GridLayout(2, 3, 16, 16));
        gridPanel.setOpaque(false);

        JButton depositBtn = UITheme.createDashboardTile("Deposit Money", "Add funds to account");
        JButton withdrawBtn = UITheme.createDashboardTile("Withdraw Money", "Cash withdrawal from balance");
        JButton balanceBtn = UITheme.createDashboardTile("Balance Enquiry", "Check live account balance");
        JButton statementBtn = UITheme.createDashboardTile("Mini Statement", "View recent transactions");
        JButton changePinBtn = UITheme.createDashboardTile("Change PIN", "Update your security PIN");
        JButton exitBtn = UITheme.createDashboardTile("Exit / Logout", "Sign out or close app");

        depositBtn.addActionListener(e -> navigateTo(new DepositFrame(session)));
        withdrawBtn.addActionListener(e -> navigateTo(new WithdrawFrame(session)));
        balanceBtn.addActionListener(e -> navigateTo(new BalanceFrame(session)));
        statementBtn.addActionListener(e -> navigateTo(new MiniStatementFrame(session)));
        changePinBtn.addActionListener(e -> navigateTo(new ChangePinFrame(session)));
        exitBtn.addActionListener(e -> handleExitOrLogout());

        gridPanel.add(depositBtn);
        gridPanel.add(withdrawBtn);
        gridPanel.add(balanceBtn);
        gridPanel.add(statementBtn);
        gridPanel.add(changePinBtn);
        gridPanel.add(exitBtn);

        actionsCard.add(selectServiceLabel, BorderLayout.NORTH);
        actionsCard.add(gridPanel, BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new BorderLayout(0, 16));
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        wrapper.add(summaryCard, BorderLayout.NORTH);
        wrapper.add(actionsCard, BorderLayout.CENTER);

        getContentRoot().add(wrapper, BorderLayout.CENTER);

        refreshLiveBalance();
    }

    private void refreshLiveBalance() {
        try {
            Account latest = accountService.getAccountByNumber(session.getAccount().getAccountNumber());
            session.getAccount().setBalance(latest.getBalance());
            session.getAccount().setStatus(latest.getStatus());
            balanceValueLabel.setText(ValidationUtil.formatCurrency(latest.getBalance()));
        } catch (SQLException ex) {
            handleDatabaseError(ex);
        }
    }

    private void handleExitOrLogout() {
        Object[] options = {"Logout to Login Screen", "Exit Application", "Cancel"};
        int choice = JOptionPane.showOptionDialog(
                this,
                "Choose whether you want to log out or close the application:",
                "Exit / Logout",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );
        if (choice == 0) {
            navigateTo(new LoginFrame());
        } else if (choice == 1) {
            System.exit(0);
        }
    }
}

