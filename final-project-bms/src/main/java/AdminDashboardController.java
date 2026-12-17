import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.math.BigDecimal;

public class AdminDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label customerCountLabel;
    @FXML private Label accountCountLabel;
    @FXML private TextArea outputArea;

    @FXML private TextField customerIdField;
    @FXML private TextField customerNameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField addressField;
    @FXML private TextField newUsernameField;
    @FXML private TextField newPasswordField;

    @FXML private TextField accountCustomerIdField;
    @FXML private TextField accountTypeField;
    @FXML private TextField openingBalanceField;
    @FXML private TextField accountNumberField;

    @FXML private TextField transactionAccountField;
    @FXML private TextField amountField;
    @FXML private TextField fromAccountField;
    @FXML private TextField toAccountField;
    @FXML private TextField transferAmountField;

    private final BankManagementSystem bms = new BankManagementSystem();
    private final AuthService authService = new AuthService();

    public void setUsername(String username) {
        welcomeLabel.setText("Welcome, " + username);
        refreshAll();
    }

    private void show(String message) {
        outputArea.setText(message);
    }

    private BigDecimal parseAmount(String input, String fieldLabel)
            throws InvalidAmountException {
        if (input == null || input.trim().isEmpty()) {
            throw new InvalidAmountException("Please enter a valid " + fieldLabel + ".");
        }

        try {
            BigDecimal value = new BigDecimal(input.trim());
            if (value.compareTo(BigDecimal.ZERO) <= 0) {
                throw new InvalidAmountException(fieldLabel + " must be greater than zero.");
            }
            if (value.scale() > 2) {
                throw new InvalidAmountException(fieldLabel + " cannot have more than 2 decimal places.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new InvalidAmountException("Please enter a valid numeric " + fieldLabel + ".");
        }
    }

    private void refreshCounts() {
        customerCountLabel.setText(
                "Customers: " + bms.getAllCustomers().size());
        accountCountLabel.setText(
                "Accounts: " + bms.getAllAccounts().size());
    }

    @FXML
    private void refreshAll() {
        try {
            refreshCounts();
            show("Dashboard refreshed.");
        } catch (Exception e) {
            show("Error refreshing dashboard.");
        }
    }

    @FXML
    private void addCustomer() {
        try {
            String id = customerIdField.getText().trim();
            String username = newUsernameField.getText().trim();
            String password = newPasswordField.getText();

            if (!username.isEmpty() && password.isEmpty()) {
                show("Please enter a password for the new customer login.");
                return;
            }
            if (username.isEmpty() && !password.isEmpty()) {
                show("Please enter a username for the new customer login.");
                return;
            }
            if (!password.isEmpty() && password.length() < Config.MIN_PASSWORD_LENGTH) {
                show("Customer password must be at least " + Config.MIN_PASSWORD_LENGTH + " characters.");
                return;
            }

            bms.createCustomer(
                    id,
                    customerNameField.getText().trim(),
                    phoneField.getText().trim(),
                    emailField.getText().trim(),
                    addressField.getText().trim()
            );

            if (!username.isEmpty()) {
                boolean created = authService.createCustomerUser(
                        username, password, id);

                if (!created) {
                    show("Customer created, but login credentials could not be created (username may already exist).");
                    refreshCounts();
                    return;
                }
            }

            show("Customer created successfully.");
            refreshCounts();

        } catch (Exception e) {
            show("Could not create customer: " + e.getMessage());
        }
    }

    @FXML
    private void searchCustomer() {
        try {
            String id = customerIdField.getText().trim();
            if (id.isEmpty()) {
                show("Please enter a Customer ID.");
                return;
            }

            Customer customer = bms.searchCustomer(id);

            if (customer == null) {
                show("Customer not found.");
                return;
            }

            customerNameField.setText(customer.getCustomerName());
            phoneField.setText(customer.getPhone());
            emailField.setText(customer.getEmail());
            addressField.setText(customer.getAddress());

            show("Customer found: " + customer.getCustomerName());

        } catch (Exception e) {
            show("Could not search customer: " + e.getMessage());
        }
    }

    @FXML
    private void updateCustomer() {
        try {
            boolean updated = bms.updateCustomer(
                    customerIdField.getText().trim(),
                    customerNameField.getText().trim(),
                    phoneField.getText().trim(),
                    emailField.getText().trim(),
                    addressField.getText().trim()
            );

            show(updated ? "Customer updated successfully."
                    : "Customer could not be updated.");

            refreshCounts();

        } catch (Exception e) {
            show("Error updating customer: " + e.getMessage());
        }
    }

    @FXML
    private void deleteCustomer() {
        try {
            String id = customerIdField.getText().trim();
            if (id.isEmpty()) {
                show("Please enter a Customer ID.");
                return;
            }

            boolean deleted = bms.deleteCustomer(id);

            show(deleted ? "Customer deleted successfully."
                    : "Customer not found or has linked accounts.");

            refreshCounts();

        } catch (Exception e) {
            show("Could not delete customer. Make sure the customer has no linked accounts.");
        }
    }

    @FXML
    private void showCustomers() {
        try {
            StringBuilder result = new StringBuilder();

            for (Customer c : bms.getAllCustomers()) {
                result.append("ID: ").append(c.getCustomerId())
                        .append("\nName: ").append(c.getCustomerName())
                        .append("\nPhone: ").append(c.getPhone())
                        .append("\nEmail: ").append(c.getEmail())
                        .append("\nAddress: ").append(c.getAddress())
                        .append("\n-------------------------\n");
            }

            show(result.length() == 0 ? "No customers found." : result.toString());

        } catch (Exception e) {
            show("Error loading customers.");
        }
    }

    @FXML
    private void openAccount() {
        try {
            String customerId = accountCustomerIdField.getText().trim();
            String type = accountTypeField.getText().trim().toUpperCase();
            BigDecimal balance = parseAmount(
                    openingBalanceField.getText(), "opening balance");

            Account account = bms.openAccount(type, customerId, balance);

            show("Account opened successfully.\nAccount number: "
                    + account.getAccountNumber());

            refreshCounts();

        } catch (Exception e) {
            show("Could not open account: " + e.getMessage());
        }
    }

    @FXML
    private void searchAccount() {
        try {
            String accNum = accountNumberField.getText().trim();
            if (accNum.isEmpty()) {
                show("Please enter an account number.");
                return;
            }

            Account account = bms.searchAccount(accNum);

            if (account == null) {
                show("Account not found.");
                return;
            }

            show("Account number: " + account.getAccountNumber()
                    + "\nCustomer ID: " + account.getCustomerId()
                    + "\nType: " + account.getType()
                    + "\nBalance: " + String.format("%.2f", account.getBalance())
                    + "\nStatus: " + account.getStatus());

        } catch (Exception e) {
            show("Error searching account: " + e.getMessage());
        }
    }

    @FXML
    private void showAccounts() {
        try {
            StringBuilder result = new StringBuilder();

            for (Account a : bms.getAllAccounts()) {
                result.append("Account: ").append(a.getAccountNumber())
                        .append("\nCustomer: ").append(a.getCustomerId())
                        .append("\nType: ").append(a.getType())
                        .append("\nBalance: ").append(String.format("%.2f", a.getBalance()))
                        .append("\nStatus: ").append(a.getStatus())
                        .append("\n-------------------------\n");
            }

            show(result.length() == 0 ? "No accounts found." : result.toString());

        } catch (Exception e) {
            show("Error loading accounts.");
        }
    }

    @FXML
    private void freezeAccount() {
        changeStatus(AccountStatus.FROZEN);
    }

    @FXML
    private void closeAccount() {
        changeStatus(AccountStatus.CLOSED);
    }

    @FXML
    private void activateAccount() {
        changeStatus(AccountStatus.ACTIVE);
    }

    private void changeStatus(AccountStatus status) {
        try {
            boolean changed = bms.changeAccountStatus(
                    accountNumberField.getText().trim(), status);

            show(changed ? "Account status changed to " + status
                    : "Account not found or status could not be changed.");

        } catch (Exception e) {
            show("Error changing account status: " + e.getMessage());
        }
    }

    @FXML
    private void deposit() {
        try {
            BigDecimal amount = parseAmount(amountField.getText(), "amount");
            bms.deposit(transactionAccountField.getText().trim(), amount);
            show("Deposit successful.");
        } catch (Exception e) {
            show("Deposit failed: " + e.getMessage());
        }
    }

    @FXML
    private void withdraw() {
        try {
            BigDecimal amount = parseAmount(amountField.getText(), "amount");
            bms.withdraw(transactionAccountField.getText().trim(), amount);
            show("Withdrawal successful.");
        } catch (Exception e) {
            show("Withdrawal failed: " + e.getMessage());
        }
    }

    @FXML
    private void transfer() {
        try {
            BigDecimal amount = parseAmount(
                    transferAmountField.getText(), "transfer amount");
            bms.transfer(
                    fromAccountField.getText().trim(),
                    toAccountField.getText().trim(),
                    amount
            );
            show("Transfer successful.");
        } catch (Exception e) {
            show("Transfer failed: " + e.getMessage());
        }
    }

    @FXML
    private void showStatement() {
        showTransactions(false);
    }

    @FXML
    private void showMiniStatement() {
        showTransactions(true);
    }

    private void showTransactions(boolean mini) {
        try {
            String accountNumber = transactionAccountField.getText().trim();
            if (accountNumber.isEmpty()) {
                show("Please enter an account number.");
                return;
            }

            StringBuilder result = new StringBuilder();

            if (mini) {
                for (Transaction t : bms.getMiniStatement(accountNumber)) {
                    appendTransaction(result, t);
                }
            } else {
                for (Transaction t : bms.getTransactions(accountNumber)) {
                    appendTransaction(result, t);
                }
            }

            show(result.length() == 0
                    ? "No transactions found."
                    : result.toString());

        } catch (Exception e) {
            show("Could not load statement: " + e.getMessage());
        }
    }

    private void appendTransaction(StringBuilder result, Transaction t) {
        result.append("Transaction ID: ").append(t.getTransactionId())
                .append("\nType: ").append(t.getTransactionType())
                .append("\nAmount: ").append(String.format("%.2f", t.getAmount()))
                .append("\nBalance after transaction: ")
                .append(String.format("%.2f", t.getResultingBalance()))
                .append("\nDate: ").append(t.getTimestamp())
                .append("\n-------------------------\n");
    }

    @FXML
    private void logout() {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/fxml/login.fxml"));

            welcomeLabel.getScene().setRoot(root);

        } catch (IOException e) {
            show("Could not log out.");
        }
    }
}