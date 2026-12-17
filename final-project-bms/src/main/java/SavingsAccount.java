import java.math.BigDecimal;
import java.math.RoundingMode;

public class SavingsAccount extends Account {

    private BigDecimal interestRate;

    public SavingsAccount(String accountNumber, String customerId,
                          BigDecimal balance) {
        this(accountNumber, customerId, balance,
                Config.SAVINGS_INTEREST_RATE, AccountStatus.ACTIVE);
    }

    public SavingsAccount(String accountNumber, String customerId,
                          BigDecimal balance, BigDecimal interestRate,
                          AccountStatus status) {

        super(accountNumber, customerId, balance, status);

        if (balance.compareTo(Config.MIN_BALANCE) < 0) {
            throw new IllegalArgumentException(
                    "Savings account requires minimum balance of "
                            + Config.MIN_BALANCE
            );
        }

        if (interestRate == null || interestRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid interest rate");
        }

        this.interestRate = interestRate.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    @Override
    public void withdraw(BigDecimal amount) throws BankException {
        checkActive();
        validateAmount(amount);

        if (getBalance().subtract(amount).compareTo(Config.MIN_BALANCE) < 0) {
            throw new InsufficientFundsException(
                    "Minimum balance violation. Must maintain "
                            + Config.MIN_BALANCE
            );
        }

        setBalance(getBalance().subtract(amount));
    }

    @Override
    public String getType() {
        return Config.SAVINGS;
    }

    @Override
    public void displayAccount() {
        super.displayAccount();
        System.out.println("Minimum Balance: " + Config.MIN_BALANCE);
        System.out.println("Interest Rate: " + interestRate + "%");
    }
}