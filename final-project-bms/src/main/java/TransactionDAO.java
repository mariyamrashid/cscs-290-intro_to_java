import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;

public class TransactionDAO {

    // Save a transaction
    public boolean addTransaction(Transaction transaction) {

        String sql = "INSERT INTO transactions "
                + "(transaction_id, transaction_type, account_number, "
                + "related_account, transfer_reference, amount, "
                + "resulting_balance, transaction_time) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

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

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error adding transaction: " + e.getMessage());
            return false;
        }
    }

    // Get all transactions for an account, oldest first
    public ArrayList<Transaction> getTransactionsByAccount(
            String accountNumber) {

        ArrayList<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT * FROM transactions "
                + "WHERE account_number = ? "
                + "ORDER BY transaction_time ASC, transaction_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, accountNumber);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(createTransactionFromResultSet(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving transactions: " + e.getMessage());
        }

        return transactions;
    }

    // Get the latest five transactions for an account
    public ArrayList<Transaction> getMiniStatement(String accountNumber) {

        ArrayList<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT * FROM transactions "
                + "WHERE account_number = ? "
                + "ORDER BY transaction_time DESC, transaction_id DESC LIMIT 5";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, accountNumber);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(createTransactionFromResultSet(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving mini statement: "
                    + e.getMessage());
        }

        return transactions;
    }

    // Convert a database row into a Transaction object
    private Transaction createTransactionFromResultSet(ResultSet rs)
            throws SQLException {

        Timestamp timestamp = rs.getTimestamp("transaction_time");

        return new Transaction(
                rs.getString("transaction_id"),
                rs.getString("transaction_type"),
                rs.getString("account_number"),
                rs.getString("related_account"),
                rs.getString("transfer_reference"),
                rs.getBigDecimal("amount"),
                rs.getBigDecimal("resulting_balance"),
                timestamp.toLocalDateTime()
        );
    }
}