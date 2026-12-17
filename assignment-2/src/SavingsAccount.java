public class SavingsAccount extends Account {

    private static final double MIN_BALANCE = 500;

    public SavingsAccount(String accountNumber, String customerId, double balance) {
        super(accountNumber, customerId, balance);
    }

    @Override
    public boolean withdraw(double amount) {
        if(getBalance() - amount >= MIN_BALANCE) {
            setBalance(getBalance() - amount);
            System.out.println("Withdrawal successful");
            return true;
        }else{
            System.out.println("Minimum balance violation");
            return false;
        }
    }
}
