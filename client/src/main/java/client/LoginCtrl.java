package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.LoginData;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginCtrl {

    @FXML
    private TextField usernameField;


    @FXML
    private PasswordField passwordField;
    private final ServerUtils server;

    private final PrimaryCtrl primaryCtrl;
    @Inject
    public LoginCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {

        this.primaryCtrl = primaryCtrl;
        this.server = server;
    }

    @FXML
    public void login() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isBlank() || password.isBlank()) {
            System.out.println("Please fill in both fields!");
            return;
        }

        try {
            // sends data to server
            LoginData request = new LoginData(username, password);
            LoginData loggedIn = server.login(request);

            System.out.println("Login successful for user: " + loggedIn.username);
            primaryCtrl.loggedInUser = loggedIn;

            primaryCtrl.showMainMenu();

        } catch (Exception e) {
            System.out.println("Login failed: " + e.getMessage());
        }
    }

    @FXML
    public void showSignUp() {
        System.out.println("Transition to sign up");
        primaryCtrl.showSignup();
    }

}