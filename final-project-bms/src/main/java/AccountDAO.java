import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class AccountDAO {

    // Add a new account
    public boolean addAccount(Account account) {

        String sql = "INSERT INTO accounts "
                + "(account_number, customer_id, account_type, balance, "
                + "status, interest_rate, overdraft_limit, overdraft_fee) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, account.getAccountNumber());
            stmt.setString(2, account.getCustomerId());
            stmt.setString(3, account.getType());
            stmt.setBigDecimal(4, account.getBalance());
            stmt.setString(5, account.getStatus().name());

            if (account instanceof SavingsAccount) {
                SavingsAccount savings = (SavingsAccount) account;
                stmt.setBigDecimal(6, savings.getInterestRate());
                stmt.setBigDecimal(7, BigDecimal.ZERO);
                stmt.setBigDecimal(8, BigDecimal.ZERO);
            } else {
                CheckingAccount checking = (CheckingAccount) account;
                stmt.setBigDecimal(6, BigDecimal.ZERO);
                stmt.setBigDecimal(7, checking.getOverdraftLimit());
                stmt.setBigDecimal(8, checking.getOverdraftFee());
            }

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error adding account: " + e.getMessage());
            return false;
        }
    }

    // Find an account using its account number
    public Account getAccountByNumber(String accountNumber) {

        String sql = "SELECT * FROM accounts WHERE account_number = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, accountNumber);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return createAccountFromResultSet(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving account: " + e.getMessage());
        }

        return null;
    }

    // Get all accounts belonging to a customer
    public ArrayList<Account> getAccountsByCustomer(String customerId) {

        ArrayList<Account> accounts = new ArrayList<>();

        String sql = "SELECT * FROM accounts WHERE customer_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, customerId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    accounts.add(createAccountFromResultSet(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving accounts: " + e.getMessage());
        }

        return accounts;
    }

    // Retrieve all accounts
    public ArrayList<Account> getAllAccounts() {

        ArrayList<Account> accounts = new ArrayList<>();

        String sql = "SELECT * FROM accounts";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                accounts.add(createAccountFromResultSet(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving accounts: " + e.getMessage());
        }

        return accounts;
    }

    // Update an account's balance and status
    public boolean updateAccount(Account account) {

        String sql = "UPDATE accounts SET balance = ?, status = ? "
                + "WHERE account_number = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBigDecimal(1, account.getBalance());
            stmt.setString(2, account.getStatus().name());
            stmt.setString(3, account.getAccountNumber());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating account: " + e.getMessage());
            return false;
        }
    }

    // Change account status
    public boolean updateAccountStatus(String accountNumber,
                                       AccountStatus status) {

        String sql = "UPDATE accounts SET status = ? "
                + "WHERE account_number = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status.name());
            stmt.setString(2, accountNumber);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating status: " + e.getMessage());
            return false;
        }
    }

    // Delete an account
    public boolean deleteAccount(String accountNumber) {

        String sql = "DELETE FROM accounts WHERE account_number = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, accountNumber);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error deleting account: " + e.getMessage());
            return false;
        }
    }

    // Convert a database row into the correct Account object
    private Account createAccountFromResultSet(ResultSet rs)
            throws SQLException {

        String type = rs.getString("account_type");
        BigDecimal balance = rs.getBigDecimal("balance");
        BigDecimal interestRate = rs.getBigDecimal("interest_rate");
        BigDecimal overdraftLimit = rs.getBigDecimal("overdraft_limit");
        BigDecimal overdraftFee = rs.getBigDecimal("overdraft_fee");

        return AccountFactory.createAccount(
                type,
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