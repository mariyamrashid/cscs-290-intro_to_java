
public class User {

    private int userId;
    private String username;
    private String passwordHash;
    private String role;
    private String customerId;

    // Constructor for creating a new user
    public User(String username, String passwordHash,
                String role, String customerId) {

        this(0, username, passwordHash, role, customerId);
    }

    // Constructor for loading a user from MySQL
    public User(int userId, String username, String passwordHash,
                String role, String customerId) {

        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required");
        }

        if (passwordHash == null || passwordHash.isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }

        if (!"ADMIN".equals(role) && !"CUSTOMER".equals(role)) {
            throw new IllegalArgumentException("Invalid user role");
        }

        if ("CUSTOMER".equals(role)
                && (customerId == null || customerId.trim().isEmpty())) {
            throw new IllegalArgumentException(
                    "Customer user must have a customer ID"
            );
        }

        this.userId = userId;
        this.username = username.trim();
        this.passwordHash = passwordHash;
        this.role = role;
        this.customerId = customerId;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRole() {
        return role;
    }

    public String getCustomerId() {
        return customerId;
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}
