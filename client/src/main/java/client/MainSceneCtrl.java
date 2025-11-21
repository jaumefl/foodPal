package client;

import com.google.inject.Inject;
import javafx.fxml.FXML;

public class MainSceneCtrl {

    private final PrimaryCtrl primaryCtrl;
    @Inject
    public MainSceneCtrl(PrimaryCtrl primaryCtrl) {
        this.primaryCtrl = primaryCtrl;
    }

    @FXML
    public void goToLogin(){
        System.out.println("Going back to login");
        primaryCtrl.showLogin();
    }



    // once you've logged in, do tings.
}