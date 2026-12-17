import java.math.BigDecimal;
import java.math.RoundingMode;

public class CheckingAccount extends Account {

    private BigDecimal overdraftLimit;
    private BigDecimal overdraftFee;

    public CheckingAccount(String accountNumber, String customerId,
                           BigDecimal balance) {
        this(accountNumber, customerId, balance,
                Config.OVERDRAFT_LIMIT, Config.OVERDRAFT_FEE,
                AccountStatus.ACTIVE);
    }

    public CheckingAccount(String accountNumber, String customerId,
                           BigDecimal balance, BigDecimal overdraftLimit,
                           BigDecimal overdraftFee, AccountStatus status) {

        super(accountNumber, customerId, balance, status);

        if (overdraftLimit == null || overdraftFee == null
                || overdraftLimit.compareTo(BigDecimal.ZERO) < 0
                || overdraftFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid overdraft settings");
        }

        if (balance.compareTo(overdraftLimit.negate()) < 0) {
            throw new IllegalArgumentException("Overdraft limit exceeded");
        }

        this.overdraftLimit = overdraftLimit.setScale(2, RoundingMode.HALF_UP);
        this.overdraftFee = overdraftFee.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }

    public BigDecimal getOverdraftFee() {
        return overdraftFee;
    }

    @Override
    public void withdraw(BigDecimal amount) throws BankException {
        checkActive();
        validateAmount(amount);

        BigDecimal newBalance = getBalance().subtract(amount);

        // Apply fee when overdraft is used
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            newBalance = newBalance.subtract(overdraftFee);
        }

        if (newBalance.compareTo(overdraftLimit.negate()) < 0) {
            throw new InsufficientFundsException(
                    "Overdraft limit exceeded"
            );
        }

        setBalance(newBalance);
    }

    @Override
    public String getType() {
        return Config.CHECKING;
    }

    @Override
    public void displayAccount() {
        super.displayAccount();
        System.out.println("Overdraft Limit: " + overdraftLimit);
        System.out.println("Overdraft Fee: " + overdraftFee);
    }
}