package client;

import com.google.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class SignUpCtrl {
    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField passwordConfirmField;

    private final PrimaryCtrl primaryCtrl;
    @Inject
    public SignUpCtrl(PrimaryCtrl primaryCtrl) {
        this.primaryCtrl = primaryCtrl;
    }

    @FXML
    public void signUp() {
        String username=usernameField.getText();
        String password=passwordField.getText();
        String passwordConfirm=passwordConfirmField.getText();
        if(password.equals("")) {
            System.out.println("Cant be empty");
            return; //implement other security checks.
        }
        // will username or password be unique?? Or will we use salting so they both can. Hmm. Question one must ask themselves.
        if(!password.equals(passwordConfirm)){
            System.out.println("Passwords don't match!");
            return;
        }
        System.out.println("Login successful!");
        // append to database
        primaryCtrl.showLogin();


    }
}
