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
    public void goToUserMangment(){
        System.out.println("Going to user manager");
        primaryCtrl.showUserManagerScene();
    }



    // once you've logged in, do tings.
}