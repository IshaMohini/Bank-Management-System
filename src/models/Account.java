package models;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Represents a customer's bank account stored in the accounts table.
 */
public class Account {

    private String accountNumber;
    private String customerId;
    private String accountType;
    private BigDecimal balance;
    private String status;
    private Timestamp openedAt;

    public Account() {
    }

    public Account(String accountNumber, String customerId, String accountType,
                   BigDecimal balance, String status, Timestamp openedAt) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.accountType = accountType;
        this.balance = balance;
        this.status = status;
        this.openedAt = openedAt;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getOpenedAt() {
        return openedAt;
    }

    public void setOpenedAt(Timestamp openedAt) {
        this.openedAt = openedAt;
    }
}

