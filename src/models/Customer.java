package models;

import java.sql.Timestamp;
import java.time.LocalDate;

/**
 * Represents a registered bank customer.
 * Inherits personal details from Person (OOP Inheritance & Polymorphism).
 */
public class Customer extends Person {

    private String customerId;
    private String idProofType;
    private String idProofNumber;
    private Timestamp createdAt;

    public Customer() {
        super();
    }

    public Customer(String customerId, String fullName, LocalDate dateOfBirth, String gender,
                    String phone, String email, String address,
                    String idProofType, String idProofNumber, Timestamp createdAt) {
        super(fullName, dateOfBirth, gender, phone, email, address);
        this.customerId = customerId;
        this.idProofType = idProofType;
        this.idProofNumber = idProofNumber;
        this.createdAt = createdAt;
    }

    @Override
    public String getDisplayIdentity() {
        return getFullName() + " (" + customerId + ")";
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getIdProofType() {
        return idProofType;
    }

    public void setIdProofType(String idProofType) {
        this.idProofType = idProofType;
    }

    public String getIdProofNumber() {
        return idProofNumber;
    }

    public void setIdProofNumber(String idProofNumber) {
        this.idProofNumber = idProofNumber;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}

