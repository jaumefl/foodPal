package client;

import com.google.inject.Inject;
import javafx.fxml.FXML;

public class UserManagmentCtrl {
    private final PrimaryCtrl primaryCtrl;
    @Inject
    public UserManagmentCtrl(PrimaryCtrl primaryCtrl) {
        this.primaryCtrl = primaryCtrl;
    }


    @FXML
    public void logout(){
        System.out.println("Going back to login");
        primaryCtrl.showLogin();
    }

    @FXML
    public void goToMain(){
        System.out.println("Going back to login");
        primaryCtrl.showMainMenu();
    }
}
