package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import models.Transaction;
import models.UserSession;
import services.TransactionService;
import utils.UITheme;
import utils.ValidationUtil;

/**
 * Displays recent transaction history (Mini Statement) fetched from MySQL.
 */
public class MiniStatementFrame extends BaseBankFrame {

    private static final int DEFAULT_LIMIT = 25;
    private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss");

    private final UserSession session;
    private final TransactionService transactionService = new TransactionService();
    private final DefaultTableModel tableModel;
    private final JLabel countLabel;

    public MiniStatementFrame(UserSession session) {
        super("Mini Statement", "Recent Account Transactions", 860, 560);
        this.session = session;
        setHeaderRightText(session.getCustomer().getDisplayIdentity());

        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(UITheme.CARD_WHITE);
        card.setBorder(UITheme.createCardBorder());

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel heading = new JLabel("Mini Statement - Account " + session.getAccount().getAccountNumber());
        heading.setFont(UITheme.FONT_HEADING);
        heading.setForeground(UITheme.NAVY_DARK);

        countLabel = new JLabel("Loading...");
        countLabel.setFont(UITheme.FONT_BODY);
        countLabel.setForeground(UITheme.TEXT_MUTED);

        topRow.add(heading, BorderLayout.WEST);
        topRow.add(countLabel, BorderLayout.EAST);

        String[] columns = {"Date & Time", "Reference No", "Type", "Amount (Rs.)", "Balance After", "Details"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setFont(UITheme.FONT_BODY);
        table.setRowHeight(28);
        table.getTableHeader().setFont(UITheme.FONT_LABEL);
        table.getTableHeader().setBackground(UITheme.NAVY_PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setGridColor(UITheme.BORDER_GRAY);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(UITheme.TEXT_PRIMARY);

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(145);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(95);
        table.getColumnModel().getColumn(3).setPreferredWidth(115);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(210);

        // Color-code DEPOSIT vs WITHDRAWAL in Type column
        table.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                setFont(UITheme.FONT_LABEL);
                String text = value == null ? "" : value.toString();
                if (!isSelected) {
                    c.setForeground("DEPOSIT".equalsIgnoreCase(text)
                            ? UITheme.SUCCESS_GREEN
                            : UITheme.DANGER_RED);
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionsPanel.setOpaque(false);

        JButton refreshBtn = UITheme.createSecondaryButton("Refresh");
        JButton backBtn = UITheme.createPrimaryButton("Back to Dashboard");

        refreshBtn.addActionListener(e -> loadTransactions());
        backBtn.addActionListener(e -> navigateTo(new DashboardFrame(session)));

        actionsPanel.add(refreshBtn);
        actionsPanel.add(backBtn);

        card.add(topRow, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        card.add(actionsPanel, BorderLayout.SOUTH);

        getContentRoot().add(card, BorderLayout.CENTER);
        loadTransactions();
    }

    private void loadTransactions() {
        tableModel.setRowCount(0);
        try {
            List<Transaction> transactions = transactionService.getMiniStatement(
                    session.getAccount().getAccountNumber(),
                    DEFAULT_LIMIT
            );

            for (Transaction txn : transactions) {
                String formattedDate = txn.getTransactionDate() != null
                        ? DATE_FMT.format(txn.getTransactionDate())
                        : "-";
                tableModel.addRow(new Object[]{
                        formattedDate,
                        txn.getReferenceNo(),
                        txn.getTransactionType(),
                        ValidationUtil.formatCurrency(txn.getAmount()),
                        ValidationUtil.formatCurrency(txn.getBalanceAfter()),
                        txn.getDescription()
                });
            }

            if (transactions.isEmpty()) {
                countLabel.setText("No transactions recorded yet.");
            } else {
                countLabel.setText("Showing latest " + transactions.size() + " transaction(s)");
            }
        } catch (SQLException ex) {
            handleDatabaseError(ex);
        }
    }
}

