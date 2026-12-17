import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class LoginController {

    @FXML private ComboBox<String> roleBox;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        roleBox.getItems().addAll("ADMIN", "CUSTOMER");
        roleBox.setValue("ADMIN");
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Enter your username and password.");
            return;
        }

        User user = authService.login(username, password);

        if (user == null) {
            messageLabel.setText("Invalid username or password.");
            return;
        }

        String selectedRole = roleBox.getValue();

        if (selectedRole == null ||
                (selectedRole.equals("ADMIN") && !user.isAdmin()) ||
                (selectedRole.equals("CUSTOMER") && user.isAdmin())) {
            messageLabel.setText("You selected the wrong account type.");
            return;
        }

        try {
            FXMLLoader loader;

            if (user.isAdmin()) {
                loader = new FXMLLoader(
                        getClass().getResource("/fxml/admin-dashboard.fxml"));
            } else {
                loader = new FXMLLoader(
                        getClass().getResource("/fxml/customer-dashboard.fxml"));
            }

            Parent root = loader.load();

            if (user.isAdmin()) {
                AdminDashboardController controller = loader.getController();
                controller.setUsername(user.getUsername());
            } else {
                CustomerDashboardController controller = loader.getController();
                controller.setUser(user);
            }

            usernameField.getScene().setRoot(root);

        } catch (IOException e) {
            messageLabel.setText("Could not open dashboard.");
            e.printStackTrace();
        }
    }
}