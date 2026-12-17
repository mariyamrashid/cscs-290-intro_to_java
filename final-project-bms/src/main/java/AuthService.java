public class AuthService {

    private UserDAO userDAO;

    public AuthService() {
        userDAO = new UserDAO();
    }

    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return null;
        }

        User user = userDAO.getUserByUsername(username.trim());

        if (user == null) {
            return null;
        }

        if (user.getPasswordHash().equals(password)) {
            return user;
        }

        return null;
    }

    public boolean createAdmin(String username, String password) {
        if (username == null || username.trim().isEmpty()
                || password == null || password.length() < Config.MIN_PASSWORD_LENGTH) {
            return false;
        }

        if (userDAO.getUserByUsername(username.trim()) != null) {
            return false;
        }

        try {
            User admin = new User(username.trim(), password, "ADMIN", null);
            return userDAO.addUser(admin);
        } catch (Exception e) {
            System.out.println("Could not create admin: " + e.getMessage());
            return false;
        }
    }

    public boolean createCustomerUser(String username, String password,
                                      String customerId) {
        if (username == null || username.trim().isEmpty()
                || password == null || password.length() < Config.MIN_PASSWORD_LENGTH
                || customerId == null || customerId.trim().isEmpty()) {
            return false;
        }

        if (userDAO.getUserByUsername(username.trim()) != null) {
            return false;
        }

        try {
            User user = new User(username.trim(), password, "CUSTOMER", customerId.trim());
            return userDAO.addUser(user);
        } catch (Exception e) {
            System.out.println("Could not create customer login: " + e.getMessage());
            return false;
        }
    }

    public boolean changePassword(String username,
                                  String oldPassword,
                                  String newPassword) {

        if (username == null || username.trim().isEmpty()
                || oldPassword == null || oldPassword.isEmpty()
                || newPassword == null || newPassword.length() < Config.MIN_PASSWORD_LENGTH) {
            return false;
        }

        User user = userDAO.getUserByUsername(username.trim());

        if (user == null) {
            return false;
        }

        if (!user.getPasswordHash().equals(oldPassword)) {
            return false;
        }

        return userDAO.updatePassword(username.trim(), newPassword);
    }
}