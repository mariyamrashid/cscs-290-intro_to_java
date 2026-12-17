import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

public class BankService {

    private CustomerDAO customerDAO;
    private AccountDAO accountDAO;
    private UserDAO userDAO;
    private TransactionDAO transactionDAO;

    public BankService() {
        customerDAO = new CustomerDAO();
        accountDAO = new AccountDAO();
        userDAO = new UserDAO();
        transactionDAO = new TransactionDAO();
    }

    private String generateAccountNumber() {
        return "ACC-" + UUID.randomUUID()
                .toString().substring(0, 8).toUpperCase();
    }

    private String generateTransactionId() {
        return "TXN-" + UUID.randomUUID().toString();
    }

    public void addCustomer(Customer customer) throws BankException {
        if (customer == null) {
            throw new BankException("Customer details are required");
        }

        if (customerDAO.getCustomerById(customer.getCustomerId()) != null) {
            throw new DuplicateRecordException(
                    "Customer ID '" + customer.getCustomerId() + "' already exists"
            );
        }

        if (!customerDAO.addCustomer(customer)) {
            throw new StorageException("Could not save customer to database");
        }
    }

    public Customer getCustomer(String customerId) {
        if (customerId == null || customerId.trim().isEmpty()) {
            return null;
        }
        return customerDAO.getCustomerById(customerId.trim());
    }

    public ArrayList<Customer> getAllCustomers() {
        return customerDAO.getAllCustomers();
    }

    public boolean updateCustomer(String customerId, String name,
                                  String phone, String email,
                                  String address) throws BankException {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new BankException("Customer ID is required");
        }

        if (customerDAO.getCustomerById(customerId.trim()) == null) {
            throw new CustomerNotFoundException("Customer not found");
        }

        try {
            Customer.validateDetails(name, phone, email, address);
        } catch (IllegalArgumentException e) {
            throw new BankException(e.getMessage());
        }

        return customerDAO.updateCustomer(
                customerId.trim(),
                name.trim(),
                phone.trim(),
                email.trim(),
                address.trim()
        );
    }

    public boolean deleteCustomer(String customerId) {
        if (customerId == null || customerId.trim().isEmpty()) {
            return false;
        }
        return customerDAO.deleteCustomer(customerId.trim());
    }

    public Account createAccount(String customerId, String type,
                                 BigDecimal openingBalance)
            throws BankException {

        if (customerId == null || customerId.trim().isEmpty()) {
            throw new BankException("Customer ID is required");
        }

        if (customerDAO.getCustomerById(customerId.trim()) == null) {
            throw new CustomerNotFoundException("Customer does not exist");
        }

        if (openingBalance == null) {
            throw new InvalidAmountException("Opening balance is required");
        }

        String accountNumber = generateAccountNumber();

        Account account;
        try {
            account = AccountFactory.createAccount(
                    type, accountNumber, customerId.trim(), openingBalance
            );
        } catch (IllegalArgumentException e) {
            throw new BankException(e.getMessage());
        }

        if (!accountDAO.addAccount(account)) {
            throw new StorageException("Could not create account in database");
        }

        return account;
    }

    public Account getAccount(String accountNumber) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            return null;
        }
        return accountDAO.getAccountByNumber(accountNumber.trim());
    }

    public ArrayList<Account> getCustomerAccounts(String customerId) {
        if (customerId == null || customerId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return accountDAO.getAccountsByCustomer(customerId.trim());
    }

    public ArrayList<Account> getAllAccounts() {
        return accountDAO.getAllAccounts();
    }

    public void deposit(String accountNumber, BigDecimal amount)
            throws BankException {
        performTransaction(accountNumber, amount, "DEPOSIT");
    }

    public void withdraw(String accountNumber, BigDecimal amount)
            throws BankException {
        performTransaction(accountNumber, amount, "WITHDRAWAL");
    }

    private void performTransaction(String accountNumber, BigDecimal amount,
                                    String type)
            throws BankException {

        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new BankException("Account number is required");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero");
        }

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                Account account = loadAccount(conn, accountNumber.trim(), true);

                if (account == null) {
                    throw new AccountNotFoundException("Account not found");
                }

                if (type.equals("DEPOSIT")) {
                    account.deposit(amount);
                } else {
                    account.withdraw(amount);
                }

                updateBalance(conn, account.getAccountNumber(), account.getBalance());

                Transaction transaction = new Transaction(
                        generateTransactionId(),
                        type,
                        account.getAccountNumber(),
                        null,
                        null,
                        amount,
                        account.getBalance()
                );

                insertTransaction(conn, transaction);

                conn.commit();

            } catch (Exception e) {
                conn.rollback();

                if (e instanceof BankException) {
                    throw (BankException) e;
                }

                throw new StorageException("Transaction could not be completed");
            }

        } catch (SQLException e) {
            throw new StorageException("Database error while processing transaction");
        }
    }

    public void transfer(String fromAccount, String toAccount,
                         BigDecimal amount) throws BankException {

        if (fromAccount == null || fromAccount.trim().isEmpty()
                || toAccount == null || toAccount.trim().isEmpty()) {
            throw new BankException("Both source and destination accounts are required");
        }

        String from = fromAccount.trim();
        String to = toAccount.trim();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero");
        }

        if (from.equals(to)) {
            throw new BankException("Cannot transfer money to the same account");
        }

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                Account sender = loadAccount(conn, from, true);
                Account receiver = loadAccount(conn, to, true);

                if (sender == null || receiver == null) {
                    throw new AccountNotFoundException("One or both accounts were not found");
                }

                sender.withdraw(amount);
                receiver.deposit(amount);

                updateBalance(conn, from, sender.getBalance());
                updateBalance(conn, to, receiver.getBalance());

                String reference = UUID.randomUUID().toString();
                LocalDateTime time = LocalDateTime.now();

                Transaction outgoing = new Transaction(
                        generateTransactionId(),
                        "TRANSFER_OUT",
                        from,
                        to,
                        reference,
                        amount,
                        sender.getBalance(),
                        time
                );

                Transaction incoming = new Transaction(
                        generateTransactionId(),
                        "TRANSFER_IN",
                        to,
                        from,
                        reference,
                        amount,
                        receiver.getBalance(),
                        time
                );

                insertTransaction(conn, outgoing);
                insertTransaction(conn, incoming);

                conn.commit();

            } catch (Exception e) {
                conn.rollback();

                if (e instanceof BankException) {
                    throw (BankException) e;
                }

                throw new StorageException("Transfer could not be completed");
            }

        } catch (SQLException e) {
            throw new StorageException("Database error while processing transfer");
        }
    }

    public boolean changeAccountStatus(String accountNumber,
                                       AccountStatus status)
            throws BankException {

        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new BankException("Account number is required");
        }

        Account account = accountDAO.getAccountByNumber(accountNumber.trim());

        if (account == null) {
            throw new AccountNotFoundException("Account not found");
        }

        try {
            account.setStatus(status);
        } catch (IllegalStateException e) {
            throw new BankException(e.getMessage());
        }

        return accountDAO.updateAccountStatus(account.getAccountNumber(), status);
    }

    public ArrayList<Transaction> getStatement(String accountNumber)
            throws BankException {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new BankException("Account number is required");
        }

        if (accountDAO.getAccountByNumber(accountNumber.trim()) == null) {
            throw new AccountNotFoundException("Account not found");
        }

        return transactionDAO.getTransactionsByAccount(accountNumber.trim());
    }

    public ArrayList<Transaction> getMiniStatement(String accountNumber)
            throws BankException {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new BankException("Account number is required");
        }

        if (accountDAO.getAccountByNumber(accountNumber.trim()) == null) {
            throw new AccountNotFoundException("Account not found");
        }

        return transactionDAO.getMiniStatement(accountNumber.trim());
    }

    public User getUser(String username) {
        return userDAO.getUserByUsername(username);
    }

    private Account loadAccount(Connection conn, String accountNumber,
                                boolean lock)
            throws SQLException {

        String sql = "SELECT * FROM accounts WHERE account_number = ?";

        if (lock) {
            sql += " FOR UPDATE";
        }

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, accountNumber);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    BigDecimal balance = rs.getBigDecimal("balance");
                    BigDecimal interestRate = rs.getBigDecimal("interest_rate");
                    BigDecimal overdraftLimit = rs.getBigDecimal("overdraft_limit");
                    BigDecimal overdraftFee = rs.getBigDecimal("overdraft_fee");

                    return AccountFactory.createAccount(
                            rs.getString("account_type"),
                            rs.getString("account_number"),
                            rs.getString("customer_id"),
                            balance != null ? balance : BigDecimal.ZERO,
                            interestRate != null ? interestRate : BigDecimal.ZERO,
                            overdraftLimit != null ? overdraftLimit : BigDecimal.ZERO,
                            overdraftFee != null ? overdraftFee : BigDecimal.ZERO,
                            AccountStatus.valueOf(rs.getString("status"))
                    );
                }
            }
        }

        return null;
    }

    private void updateBalance(Connection conn, String accountNumber,
                               BigDecimal balance)
            throws SQLException {

        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, balance);
            stmt.setString(2, accountNumber);
            stmt.executeUpdate();
        }
    }

    private void insertTransaction(Connection conn, Transaction transaction)
            throws SQLException {

        String sql = "INSERT INTO transactions "
                + "(transaction_id, transaction_type, account_number, "
                + "related_account, transfer_reference, amount, "
                + "resulting_balance, transaction_time) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, transaction.getTransactionId());
            stmt.setString(2, transaction.getTransactionType());
            stmt.setString(3, transaction.getAccountNumber());
            stmt.setString(4, transaction.getRelatedAccount());
            stmt.setString(5, transaction.getTransferReference());
            stmt.setBigDecimal(6, transaction.getAmount());
            stmt.setBigDecimal(7, transaction.getResultingBalance());
            stmt.setTimestamp(
                    8, Timestamp.valueOf(transaction.getTimestamp())
            );
            stmt.executeUpdate();
        }
    }
}