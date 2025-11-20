package client;

import com.google.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginCtrl {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    private final PrimaryCtrl primaryCtrl;
    @Inject
    public LoginCtrl(PrimaryCtrl primaryCtrl) {
        this.primaryCtrl = primaryCtrl;
    }

    @FXML
    public void login() {
        var username = usernameField.getText();
        var password = passwordField.getText();

        if (username.isBlank() || password.isBlank()) {
            System.out.println("Please fill both fields!");
            return;
        }

        // Example logic — replace with API later. Somehow.
        if (username.equals("admin") && password.equals("1234")) {
            System.out.println("Login successful!");
            primaryCtrl.showMainMenu();
        } else {
            System.out.println("Invalid credentials.");
        }
    }

    @FXML
    public void showSignUp() {
        System.out.println("Transition to sign up");
        primaryCtrl.showSignup();
    }
}