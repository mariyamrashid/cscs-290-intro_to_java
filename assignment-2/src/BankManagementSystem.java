public class BankManagementSystem {
    private Customer[] customers;
    private Account[] accounts;
    private Transaction[] transactions;
    private int transactionCount;

    private int customerCount;
    private int accountCount;

    public BankManagementSystem() {
        customers = new Customer[100];
        accounts = new Account[100];
        transactions = new Transaction[100];
        transactionCount = 0;
        customerCount = 0;
        accountCount = 0;
    }

    public void addCustomer(Customer customer) {
        customers[customerCount] = customer;
        customerCount++;
    }

    public void addAccount(Account account) {
        accounts[accountCount] = account;
        accountCount++;
    }

    public Customer searchCustomer(String customerId) {
        for(int i = 0; i < customerCount; i++) {
            if(customers[i].getCustomerId().equals(customerId)) {
                return customers[i];
            }
        }
        return null;
    }

    public Account searchAccount(String accountNumber) {
        for(int i = 0; i < accountCount; i++) {
            if(accounts[i].getAccountNumber().equals(accountNumber)) {
                return accounts[i];
            }
        }
        return null;
    }

    public void deposit(String accountNumber, double amount) {
        Account account = searchAccount(accountNumber);
        if(account != null) {
            account.deposit(amount);
            String transactionId = "T" + (transactionCount+ 1);
            transactions[transactionCount] = new Transaction(transactionId, "Deposit", accountNumber, amount);
            transactionCount++;
            System.out.println("Deposit successful");
        } else {
            System.out.println("Account not found");
        }
    }

    public void withdraw(String accountNumber, double amount) {
        Account account = searchAccount(accountNumber);
        if(account != null) {
            account.withdraw(amount);
            String transactionId = "T" + (transactionCount+ 1);
            transactions[transactionCount] = new Transaction(transactionId,"Withdrawal", accountNumber, amount);
            transactionCount++;
        } else {
            System.out.println("Account not found");
        }
    }

    public void displayAllCustomers() {
        for(int i = 0; i < customerCount; i++) {
            customers[i].displayCustomer();
        }
    }

    public void displayAllAccounts() {
        for(int i = 0; i < accountCount; i++) {
            accounts[i].displayAccount();
            System.out.println();
        }
    }

    public void displayTransactions() {
        if(transactionCount == 0){
            System.out.println("No transactions found");
            return;
        }
        for(int i = 0; i < transactionCount; i++) {
            transactions[i].displayTransaction();
        }
    }

    public void transfer(String fromAccount, String toAccount, double amount) {
        Account sender = searchAccount(fromAccount);
        Account receiver = searchAccount(toAccount);
        if(sender == null || receiver == null) {
            System.out.println("Account not found");
            return;
        }
        if(amount <= 0) {
            System.out.println("Invalid amount");
            return;
        }
        sender.withdraw(amount);
        receiver.deposit(amount);
        System.out.println("Transfer successful");
    }
}
