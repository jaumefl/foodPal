package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.LoginData;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginCtrl {

    @FXML
    private TextField usernameField;

    @FXML
    private TextField serverAddressField;

    @FXML
    private Label invalidServerField;

    @FXML
    private PasswordField passwordField;

    private final ServerUtils server;
    private final PrimaryCtrl primaryCtrl;

    @Inject
    public LoginCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {

        this.primaryCtrl = primaryCtrl;
        this.server = server;
    }
    /**
     * Method to connect the user to the server at the address given by config.
     * */
    @FXML
    public void updateServerAddress(){

        System.out.println("Server Address Updated.");
        invalidServerField.setVisible(false);

        if(server.setServerAddress(serverAddressField.getText())){
            System.out.println("Valid server address.");
        }
        else
        {
            System.out.println("Invalid server address, please try again.");
            invalidServerField.setVisible(true);
        }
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