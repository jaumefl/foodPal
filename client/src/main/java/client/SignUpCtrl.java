package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.LoginData;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class SignUpCtrl {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmField;

    private final PrimaryCtrl primary;
    private final ServerUtils server;

    @Inject
    public SignUpCtrl(PrimaryCtrl primary, ServerUtils server) {
        this.primary = primary;
        this.server = server;
    }

    @FXML
    public void signUp() {
        var username = usernameField.getText();
        var password = passwordField.getText();
        var confirm = confirmField.getText();

        if (username.isBlank() || password.isBlank()) {
            System.out.println("Fields cannot be empty!");
            return;
        }

        if (!password.equals(confirm)) {
            System.out.println("Passwords do not match!");
            return;
        }

        try {
            server.signup(new LoginData(username, password));
            System.out.println("Signup OK");
            primary.showLogin();
        } catch (Exception e) {
            System.out.println("Signup failed: username exists");
        }
    }

    @FXML
    public void goToLogin(){
        System.out.println("Going back to login");
        primary.showLogin();
    }
}
