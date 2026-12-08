package ui;

import java.math.BigDecimal;
import java.sql.SQLException;
import models.Transaction;
import models.UserSession;

/**
 * Screen for withdrawing cash from the logged-in customer's account.
 */
public class WithdrawFrame extends AbstractTransactionFrame {

    public WithdrawFrame(UserSession session) {
        super(
                session,
                "Withdraw Money",
                "ATM Cash Withdrawal",
                "Withdraw Funds",
                "Confirm Withdrawal",
                false
        );
    }

    @Override
    protected Transaction executeTransaction(BigDecimal amount, String remarks) throws SQLException {
        return transactionService.withdraw(session.getAccount().getAccountNumber(), amount, remarks);
    }

    @Override
    protected String getReceiptHeader() {
        return "Withdrawal Successful!";
    }
}

