package ui;

import java.math.BigDecimal;
import java.sql.SQLException;
import models.Transaction;
import models.UserSession;

/**
 * Screen for depositing funds into the logged-in customer's account.
 */
public class DepositFrame extends AbstractTransactionFrame {

    public DepositFrame(UserSession session) {
        super(
                session,
                "Deposit Money",
                "Cash / Account Deposit",
                "Deposit Funds",
                "Confirm Deposit",
                true
        );
    }

    @Override
    protected Transaction executeTransaction(BigDecimal amount, String remarks) throws SQLException {
        return transactionService.deposit(session.getAccount().getAccountNumber(), amount, remarks);
    }

    @Override
    protected String getReceiptHeader() {
        return "Deposit Successful!";
    }
}

