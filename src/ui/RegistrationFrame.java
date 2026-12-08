package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import models.Customer;
import models.UserSession;
import services.AccountService;
import utils.UITheme;
import utils.ValidationUtil;

/**
 * Customer registration screen for opening a new bank account.
 */
public class RegistrationFrame extends BaseBankFrame {

    private final AccountService accountService = new AccountService();

    private final JTextField fullNameField = UITheme.createTextField(22);
    private final JTextField dobField = UITheme.createTextField(22);
    private final JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
    private final JTextField phoneField = UITheme.createTextField(22);
    private final JTextField emailField = UITheme.createTextField(22);
    private final JTextArea addressArea = new JTextArea(3, 22);
    private final JComboBox<String> idTypeBox = new JComboBox<>(
            new String[]{"Aadhaar", "PAN", "Passport", "Voter ID", "Driving License"}
    );
    private final JTextField idNumberField = UITheme.createTextField(22);
    private final JComboBox<String> accountTypeBox = new JComboBox<>(new String[]{"SAVINGS", "CURRENT"});
    private final JTextField initialDepositField = UITheme.createTextField(22);
    private final JPasswordField pinField = UITheme.createPasswordField(22);
    private final JPasswordField confirmPinField = UITheme.createPasswordField(22);

    public RegistrationFrame() {
        super("New Account Registration", "Open a New Bank Account", 760, 720);

        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(UITheme.CARD_WHITE);
        card.setBorder(UITheme.createCardBorder());

        JLabel heading = new JLabel("Customer Registration & KYC Form");
        heading.setFont(UITheme.FONT_HEADING);
        heading.setForeground(UITheme.NAVY_DARK);

        dobField.setToolTipText("Format: YYYY-MM-DD (e.g., 2001-05-18)");
        initialDepositField.setText("1000.00");

        addressArea.setFont(UITheme.FONT_INPUT);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        JScrollPane addressScroll = new JScrollPane(addressArea);
        addressScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_GRAY, 1));

        styleCombo(genderBox);
        styleCombo(idTypeBox);
        styleCombo(accountTypeBox);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        int row = 0;
        addFormRow(formPanel, gbc, row++, "Full Name *:", fullNameField);
        addFormRow(formPanel, gbc, row++, "Date of Birth (YYYY-MM-DD) *:", dobField);
        addFormRow(formPanel, gbc, row++, "Gender *:", genderBox);
        addFormRow(formPanel, gbc, row++, "Phone Number *:", phoneField);
        addFormRow(formPanel, gbc, row++, "Email Address *:", emailField);
        addFormRow(formPanel, gbc, row++, "Residential Address *:", addressScroll);
        addFormRow(formPanel, gbc, row++, "ID Proof Type *:", idTypeBox);
        addFormRow(formPanel, gbc, row++, "ID Proof Number *:", idNumberField);
        addFormRow(formPanel, gbc, row++, "Account Type *:", accountTypeBox);
        addFormRow(formPanel, gbc, row++, "Initial Deposit (Rs.) *:", initialDepositField);
        addFormRow(formPanel, gbc, row++, "Create PIN (4-6 digits) *:", pinField);
        addFormRow(formPanel, gbc, row,   "Confirm PIN *:", confirmPinField);

        JScrollPane formScroll = new JScrollPane(formPanel);
        formScroll.setBorder(null);
        formScroll.getViewport().setBackground(UITheme.CARD_WHITE);
        formScroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        JButton backBtn = UITheme.createSecondaryButton("Back to Login");
        JButton clearBtn = UITheme.createSecondaryButton("Clear");
        JButton submitBtn = UITheme.createSuccessButton("Create Account");

        backBtn.addActionListener(e -> navigateTo(new LoginFrame()));
        clearBtn.addActionListener(e -> clearForm());
        submitBtn.addActionListener(e -> performRegistration());

        buttonPanel.add(backBtn);
        buttonPanel.add(clearBtn);
        buttonPanel.add(submitBtn);

        card.add(heading, BorderLayout.NORTH);
        card.add(formScroll, BorderLayout.CENTER);
        card.add(buttonPanel, BorderLayout.SOUTH);

        getContentRoot().add(card, BorderLayout.CENTER);
        getRootPane().setDefaultButton(submitBtn);
    }

    private void performRegistration() {
        String fullName = fullNameField.getText().trim();
        String dobText = dobField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String address = addressArea.getText().trim();
        String idNumber = idNumberField.getText().trim();
        String depositText = initialDepositField.getText().trim();
        String pin = new String(pinField.getPassword());
        String confirmPin = new String(confirmPinField.getPassword());

        String error = firstNonNull(
                ValidationUtil.validateFullName(fullName),
                ValidationUtil.validateDateOfBirth(dobText),
                ValidationUtil.validatePhone(phone),
                ValidationUtil.validateEmail(email),
                ValidationUtil.validateAddress(address),
                ValidationUtil.validateIdProofNumber(idNumber),
                ValidationUtil.validatePin(pin)
        );
        if (error != null) {
            showWarning(error);
            return;
        }
        if (!pin.equals(confirmPin)) {
            showWarning("PIN and Confirm PIN do not match.");
            return;
        }

        BigDecimal initialDeposit;
        try {
            initialDeposit = ValidationUtil.parseOpeningDeposit(depositText);
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
            return;
        }

        Customer customer = new Customer();
        customer.setFullName(fullName);
        customer.setDateOfBirth(LocalDate.parse(dobText));
        customer.setGender((String) genderBox.getSelectedItem());
        customer.setPhone(phone);
        customer.setEmail(email);
        customer.setAddress(address);
        customer.setIdProofType((String) idTypeBox.getSelectedItem());
        customer.setIdProofNumber(idNumber);

        String accountType = (String) accountTypeBox.getSelectedItem();

        try {
            UserSession created = accountService.registerCustomer(customer, accountType, initialDeposit, pin);
            String summary = "Account Created Successfully!\n\n"
                    + "Customer Name  : " + created.getCustomer().getFullName() + "\n"
                    + "Customer ID    : " + created.getCustomer().getCustomerId() + "\n"
                    + "Account Number : " + created.getAccount().getAccountNumber() + "\n"
                    + "Account Type   : " + created.getAccount().getAccountType() + "\n"
                    + "Opening Balance: " + ValidationUtil.formatCurrency(created.getAccount().getBalance()) + "\n\n"
                    + "Please keep your Customer ID / Account Number safe for future logins.";
            showSuccess(summary);
            navigateTo(new LoginFrame(created.getCustomer().getCustomerId()));
        } catch (IllegalArgumentException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            handleDatabaseError(ex);
        }
    }

    private void clearForm() {
        fullNameField.setText("");
        dobField.setText("");
        genderBox.setSelectedIndex(0);
        phoneField.setText("");
        emailField.setText("");
        addressArea.setText("");
        idTypeBox.setSelectedIndex(0);
        idNumberField.setText("");
        accountTypeBox.setSelectedIndex(0);
        initialDepositField.setText("0.00");
        pinField.setText("");
        confirmPinField.setText("");
        fullNameField.requestFocusInWindow();
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(UITheme.FONT_LABEL);
        label.setForeground(UITheme.TEXT_PRIMARY);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(UITheme.FONT_INPUT);
        combo.setBackground(java.awt.Color.WHITE);
    }

    private String firstNonNull(String... errors) {
        for (String err : errors) {
            if (err != null) {
                return err;
            }
        }
        return null;
    }
}

