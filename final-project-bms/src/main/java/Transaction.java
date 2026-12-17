import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public class Transaction {

    private String transactionId;
    private String transactionType;
    private String accountNumber;
    private String relatedAccount;
    private String transferReference;

    private BigDecimal amount;
    private BigDecimal resultingBalance;
    private LocalDateTime timestamp;

    // Constructor for creating a new transaction
    public Transaction(String transactionId, String transactionType,
                       String accountNumber, String relatedAccount,
                       String transferReference, BigDecimal amount,
                       BigDecimal resultingBalance) {

        this(transactionId, transactionType, accountNumber,
                relatedAccount, transferReference, amount,
                resultingBalance, LocalDateTime.now());
    }

    // Constructor for retrieving a transaction from MySQL
    public Transaction(String transactionId, String transactionType,
                       String accountNumber, String relatedAccount,
                       String transferReference, BigDecimal amount,
                       BigDecimal resultingBalance, LocalDateTime timestamp) {

        if (transactionId == null || transactionId.trim().isEmpty()
                || transactionType == null
                || accountNumber == null
                || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid transaction details");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0
                || resultingBalance == null) {
            throw new IllegalArgumentException(
                    "Invalid transaction amount or balance"
            );
        }

        if (timestamp == null) {
            throw new IllegalArgumentException("Timestamp is required");
        }

        this.transactionId = transactionId;
        this.transactionType = transactionType;
        this.accountNumber = accountNumber;
        this.relatedAccount = relatedAccount;
        this.transferReference = transferReference;
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.resultingBalance = resultingBalance.setScale(2, RoundingMode.HALF_UP);
        this.timestamp = timestamp;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getRelatedAccount() {
        return relatedAccount;
    }

    public String getTransferReference() {
        return transferReference;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getResultingBalance() {
        return resultingBalance;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void displayTransaction() {
        System.out.println(
                transactionId + " | "
                        + transactionType + " | "
                        + accountNumber + " | "
                        + String.format("%.2f", amount) + " | "
                        + timestamp
        );
    }
}