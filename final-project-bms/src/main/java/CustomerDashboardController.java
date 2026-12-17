import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;

public class CustomerDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label passwordMessage;

    @FXML private TextArea profileArea;
    @FXML private TextArea accountsArea;
    @FXML private TextArea transactionArea;

    @FXML private TextField accountNumberField;
    @FXML private TextField amountField;
    @FXML private TextField receiverAccountField;
    @FXML private TextField transferAmountField;

    @FXML private PasswordField oldPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;

    private final BankManagementSystem bms = new BankManagementSystem();
    private final AuthService authService = new AuthService();

    private User currentUser;

    public void setUser(User user) {
        currentUser = user;
        welcomeLabel.setText("Welcome, " + user.getUsername());

        refreshProfile();
        refreshAccounts();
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

    @FXML
    private void refreshProfile() {
        if (currentUser == null) return;

        Customer customer = bms.searchCustomer(currentUser.getCustomerId());

        if (customer == null) {
            profileArea.setText("Customer profile not found.");
            return;
        }

        profileArea.setText(
                "Customer ID: " + customer.getCustomerId()
                        + "\nName: " + customer.getCustomerName()
                        + "\nPhone: " + customer.getPhone()
                        + "\nEmail: " + customer.getEmail()
                        + "\nAddress: " + customer.getAddress()
        );
    }

    @FXML
    private void refreshAccounts() {
        if (currentUser == null) return;

        try {
            ArrayList<Account> accounts =
                    bms.getCustomerAccounts(currentUser.getCustomerId());

            StringBuilder result = new StringBuilder();

            for (Account a : accounts) {
                result.append("Account number: ")
                        .append(a.getAccountNumber())
                        .append("\nType: ").append(a.getType())
                        .append("\nBalance: ").append(String.format("%.2f", a.getBalance()))
                        .append("\nStatus: ").append(a.getStatus())
                        .append("\n-------------------------\n");
            }

            accountsArea.setText(result.length() == 0
                    ? "You do not have any accounts yet."
                    : result.toString());

        } catch (Exception e) {
            accountsArea.setText("Could not load accounts.");
        }
    }

    private boolean ownsAccount(String accountNumber) {
        if (currentUser == null || accountNumber == null || accountNumber.trim().isEmpty()) {
            return false;
        }

        for (Account account :
                bms.getCustomerAccounts(currentUser.getCustomerId())) {
            if (account.getAccountNumber().equals(accountNumber.trim())) {
                return true;
            }
        }

        return false;
    }

    @FXML
    private void deposit() {
        try {
            String account = accountNumberField.getText().trim();
            if (account.isEmpty()) {
                transactionArea.setText("Please enter your account number.");
                return;
            }

            if (!ownsAccount(account)) {
                transactionArea.setText("This account does not belong to you.");
                return;
            }

            BigDecimal amount = parseAmount(amountField.getText(), "amount");
            bms.deposit(account, amount);

            transactionArea.setText("Deposit successful.");
            refreshAccounts();

        } catch (Exception e) {
            transactionArea.setText("Deposit failed: " + e.getMessage());
        }
    }

    @FXML
    private void withdraw() {
        try {
            String account = accountNumberField.getText().trim();
            if (account.isEmpty()) {
                transactionArea.setText("Please enter your account number.");
                return;
            }

            if (!ownsAccount(account)) {
                transactionArea.setText("This account does not belong to you.");
                return;
            }

            BigDecimal amount = parseAmount(amountField.getText(), "amount");
            bms.withdraw(account, amount);

            transactionArea.setText("Withdrawal successful.");
            refreshAccounts();

        } catch (Exception e) {
            transactionArea.setText("Withdrawal failed: " + e.getMessage());
        }
    }

    @FXML
    private void transfer() {
        try {
            String sender = accountNumberField.getText().trim();
            String receiver = receiverAccountField.getText().trim();

            if (sender.isEmpty() || receiver.isEmpty()) {
                transactionArea.setText("Please enter both your account number and the recipient account number.");
                return;
            }

            if (!ownsAccount(sender)) {
                transactionArea.setText("The sender account does not belong to you.");
                return;
            }

            BigDecimal amount = parseAmount(
                    transferAmountField.getText(), "transfer amount");

            bms.transfer(sender, receiver, amount);

            transactionArea.setText("Transfer successful.");
            refreshAccounts();

        } catch (Exception e) {
            transactionArea.setText("Transfer failed: " + e.getMessage());
        }
    }

    @FXML
    private void miniStatement() {
        showStatement(true);
    }

    @FXML
    private void fullStatement() {
        showStatement(false);
    }

    private void showStatement(boolean mini) {
        try {
            String account = accountNumberField.getText().trim();
            if (account.isEmpty()) {
                transactionArea.setText("Please enter your account number.");
                return;
            }

            if (!ownsAccount(account)) {
                transactionArea.setText("This account does not belong to you.");
                return;
            }

            StringBuilder result = new StringBuilder();

            ArrayList<Transaction> transactions = mini
                    ? bms.getMiniStatement(account)
                    : bms.getTransactions(account);

            for (Transaction t : transactions) {
                result.append("Transaction ID: ")
                        .append(t.getTransactionId())
                        .append("\nType: ").append(t.getTransactionType())
                        .append("\nAmount: ").append(String.format("%.2f", t.getAmount()))
                        .append("\nBalance after transaction: ")
                        .append(String.format("%.2f", t.getResultingBalance()))
                        .append("\nDate: ").append(t.getTimestamp())
                        .append("\n-------------------------\n");
            }

            transactionArea.setText(result.length() == 0
                    ? "No transactions found."
                    : result.toString());

        } catch (Exception e) {
            transactionArea.setText("Could not load statement: " + e.getMessage());
        }
    }

    @FXML
    private void changePassword() {
        String oldPassword = oldPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (oldPassword.isEmpty() || newPassword.isEmpty()
                || confirmPassword.isEmpty()) {
            passwordMessage.setText("Fill in all password fields.");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            passwordMessage.setText("The new passwords do not match.");
            return;
        }

        if (newPassword.length() < Config.MIN_PASSWORD_LENGTH) {
            passwordMessage.setText("Password must be at least " + Config.MIN_PASSWORD_LENGTH + " characters.");
            return;
        }

        boolean changed = authService.changePassword(
                currentUser.getUsername(), oldPassword, newPassword);

        if (changed) {
            passwordMessage.setText("Password changed successfully.");
            oldPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();
        } else {
            passwordMessage.setText("Current password is incorrect.");
        }
    }

    @FXML
    private void logout() {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/fxml/login.fxml"));

            welcomeLabel.getScene().setRoot(root);

        } catch (IOException e) {
            transactionArea.setText("Could not log out.");
        }
    }
}