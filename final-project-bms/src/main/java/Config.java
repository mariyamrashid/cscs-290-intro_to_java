import java.math.BigDecimal;

public class Config {

    // Account types
    public static final String SAVINGS = "SAVINGS";
    public static final String CHECKING = "CHECKING";

    // Savings account rules
    public static final BigDecimal MIN_BALANCE = new BigDecimal("500.00");
    public static final BigDecimal SAVINGS_INTEREST_RATE = new BigDecimal("2.50");

    // Checking account rules
    public static final BigDecimal OVERDRAFT_LIMIT = new BigDecimal("1000.00");
    public static final BigDecimal OVERDRAFT_FEE = new BigDecimal("50.00");

    // Transaction guardrails
    public static final BigDecimal MAX_TRANSACTION_AMOUNT = new BigDecimal("10000000.00");
    public static final int MIN_PASSWORD_LENGTH = 6;

    private Config() {
    }
}