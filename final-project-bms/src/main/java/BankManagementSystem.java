import java.math.BigDecimal;
import java.util.ArrayList;

public class BankManagementSystem {

    private BankService bankService;

    public BankManagementSystem() {
        bankService = new BankService();
    }

    // Customer operations

    public void createCustomer(String customerId, String customerName,
                               String phone, String email, String address)
            throws BankException {

        Customer customer;

        try {
            customer = new Customer(
                    customerId, customerName, phone, email, address
            );
        } catch (IllegalArgumentException e) {
            throw new BankException(e.getMessage());
        }

        bankService.addCustomer(customer);
    }

    public Customer searchCustomer(String customerId) {
        return bankService.getCustomer(customerId);
    }

    public ArrayList<Customer> getAllCustomers() {
        return bankService.getAllCustomers();
    }

    public boolean updateCustomer(String customerId, String name,
                                  String phone, String email,
                                  String address)
            throws BankException {
        return bankService.updateCustomer(
                customerId, name, phone, email, address
        );
    }

    public boolean deleteCustomer(String customerId) {
        return bankService.deleteCustomer(customerId);
    }

    // Account operations

    public Account searchAccount(String accountNumber) {
        return bankService.getAccount(accountNumber);
    }

    public ArrayList<Account> getAllAccounts() {
        return bankService.getAllAccounts();
    }

    public ArrayList<Account> getCustomerAccounts(String customerId) {
        return bankService.getCustomerAccounts(customerId);
    }

    public Account openAccount(String type, String customerId,
                               BigDecimal initialBalance)
            throws BankException {

        return bankService.createAccount(
                customerId, type, initialBalance
        );
    }

    public BigDecimal getBalance(String accountNumber)
            throws BankException {

        Account account = bankService.getAccount(accountNumber);

        if (account == null) {
            throw new AccountNotFoundException("Account not found");
        }

        return account.getBalance();
    }

    public void deposit(String accountNumber, BigDecimal amount)
            throws BankException {
        bankService.deposit(accountNumber, amount);
    }

    public void withdraw(String accountNumber, BigDecimal amount)
            throws BankException {
        bankService.withdraw(accountNumber, amount);
    }

    public void transfer(String fromAccount, String toAccount,
                         BigDecimal amount) throws BankException {
        bankService.transfer(fromAccount, toAccount, amount);
    }

    public boolean changeAccountStatus(String accountNumber,
                                       AccountStatus status)
            throws BankException {
        return bankService.changeAccountStatus(accountNumber, status);
    }

    // Transaction operations

    public ArrayList<Transaction> getTransactions(String accountNumber)
            throws BankException {
        return bankService.getStatement(accountNumber);
    }

    public ArrayList<Transaction> getMiniStatement(String accountNumber)
            throws BankException {
        return bankService.getMiniStatement(accountNumber);
    }
}