public abstract class Account{
    private String accountNumber;
    private String customerId;
    private double balance;

    public Account(String accountNumber, String customerId, double balance){
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.balance = balance;
    }
    public String getAccountNumber() {
        return accountNumber;
    }

    public String getCustomerId() {
        return customerId;
    }

    public double getBalance() {
        return balance;
    }

    protected void setBalance(double balance) {
        this.balance = balance;
    }

    public void deposit(double amount) {
        if(amount > 0) {
            balance += amount;
        }
    }

    public abstract boolean withdraw(double amount);

    public void displayAccount() {
        System.out.println("Account Number: " + accountNumber);
        System.out.println("Customer ID: " + customerId);
        System.out.println("Balance: " + balance);
    }
}
