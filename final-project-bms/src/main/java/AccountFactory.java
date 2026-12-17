import java.math.BigDecimal;

public class AccountFactory {

    public static Account createAccount(String type, String accountNumber,
                                        String customerId, BigDecimal balance) {
        if (type == null) {
            throw new IllegalArgumentException("Account type is required");
        }

        if (type.equalsIgnoreCase(Config.SAVINGS)) {
            return new SavingsAccount(accountNumber, customerId, balance);
        }

        if (type.equalsIgnoreCase(Config.CHECKING)) {
            return new CheckingAccount(accountNumber, customerId, balance);
        }

        throw new IllegalArgumentException("Unknown account type: " + type);
    }

    public static Account createAccount(String type, String accountNumber,
                                        String customerId, BigDecimal balance,
                                        BigDecimal interestRate,
                                        BigDecimal overdraftLimit,
                                        BigDecimal overdraftFee,
                                        AccountStatus status) {
        if (type == null) {
            throw new IllegalArgumentException("Account type is required");
        }

        if (type.equalsIgnoreCase(Config.SAVINGS)) {
            return new SavingsAccount(
                    accountNumber, customerId, balance, interestRate, status
            );
        }

        if (type.equalsIgnoreCase(Config.CHECKING)) {
            return new CheckingAccount(
                    accountNumber, customerId, balance,
                    overdraftLimit, overdraftFee, status
            );
        }

        throw new IllegalArgumentException("Unknown account type: " + type);
    }

    private AccountFactory() {
    }
}