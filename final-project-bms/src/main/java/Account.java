import java.math.BigDecimal;
import java.math.RoundingMode;

public abstract class Account {

    private String accountNumber;
    private String customerId;
    private BigDecimal balance;
    private AccountStatus status;

    public Account(String accountNumber, String customerId,
                   BigDecimal balance, AccountStatus status) {

        if (accountNumber == null || accountNumber.trim().isEmpty()
                || customerId == null || customerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid account details");
        }

        if (balance == null) {
            throw new IllegalArgumentException("Invalid balance");
        }

        if (status == null) {
            throw new IllegalArgumentException("Invalid account status");
        }

        this.accountNumber = accountNumber.trim();
        this.customerId = customerId.trim();
        this.balance = balance.setScale(2, RoundingMode.HALF_UP);
        this.status = status;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getCustomerId() {
        return customerId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public void setBalance(BigDecimal balance) {
        if (balance == null) {
            throw new IllegalArgumentException("Invalid balance");
        }
        this.balance = balance.setScale(2, RoundingMode.HALF_UP);
    }

    public void setStatus(AccountStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Invalid status");
        }

        if (this.status == AccountStatus.CLOSED
                && status != AccountStatus.CLOSED) {
            throw new IllegalStateException(
                    "Closed accounts cannot be reactivated"
            );
        }

        this.status = status;
    }

    protected void checkActive() throws BankException {
        if (status != AccountStatus.ACTIVE) {
            throw new BankException(
                    "Account is " + status + " and cannot perform transactions"
            );
        }
    }

    protected void validateAmount(BigDecimal amount)
            throws InvalidAmountException {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException(
                    "Amount must be greater than zero"
            );
        }

        if (amount.scale() > 2) {
            throw new InvalidAmountException(
                    "Amount cannot have more than 2 decimal places"
            );
        }

        if (amount.compareTo(Config.MAX_TRANSACTION_AMOUNT) > 0) {
            throw new InvalidAmountException(
                    "Amount exceeds the maximum single transaction limit of "
                            + Config.MAX_TRANSACTION_AMOUNT
            );
        }
    }

    public void deposit(BigDecimal amount) throws BankException {
        checkActive();
        validateAmount(amount);
        balance = balance.add(amount).setScale(2, RoundingMode.HALF_UP);
    }

    public abstract void withdraw(BigDecimal amount) throws BankException;

    public abstract String getType();

    public void displayAccount() {
        System.out.println("Account Number: " + accountNumber);
        System.out.println("Customer ID: " + customerId);
        System.out.println("Account Type: " + getType());
        System.out.printf("Balance: %.2f%n", balance);
        System.out.println("Status: " + status);
    }
}