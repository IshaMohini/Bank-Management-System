package models;

/**
 * Holds the authenticated customer and active bank account for the logged-in session.
 */
public class UserSession {

    private final Customer customer;
    private final Account account;

    public UserSession(Customer customer, Account account) {
        this.customer = customer;
        this.account = account;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Account getAccount() {
        return account;
    }
}

