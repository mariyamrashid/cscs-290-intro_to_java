public class CheckingAccount extends Account {

    private static final double OVERDRAFT_LIMIT = 1000;

    public CheckingAccount(String accountNumber, String customerId, double balance) {
        super(accountNumber, customerId, balance);
    }

    @Override
    public boolean withdraw(double amount) {
        if(getBalance() + OVERDRAFT_LIMIT >= amount) {
            super.setBalance(getBalance() - amount);
            System.out.println("Withdrawal successful");
            return true;
        } else {
            System.out.println("Overdraft limit exceeded");
            return false;
        }
    }
}