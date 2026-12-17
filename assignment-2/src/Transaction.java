public class Transaction {

    private String transactionId;
    private String transactionType;
    private String accountNumber;
    private double amount;

    public Transaction(String transactionId, String transactionType, String accountNumber, double amount) {
        this.transactionId = transactionId;
        this.transactionType = transactionType;
        this.accountNumber = accountNumber;
        this.amount = amount;
    }

    public void displayTransaction() {
        System.out.println(transactionId + " | " + transactionType + " | " + accountNumber + " | " + amount);
    }
}