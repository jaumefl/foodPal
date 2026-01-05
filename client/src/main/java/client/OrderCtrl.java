package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import javafx.fxml.FXML;

public class  OrderCtrl {
    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;


    /**
     * Injects the current primaryCTRL and Server inside of the controller.
     * @param primaryCtrl = primary controller
     * @param server = current server we're running on.
     */
    @Inject
    public OrderCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.primaryCtrl = primaryCtrl;
        this.server = server;
    }

    @FXML
    public void orderByName(){
        primaryCtrl.mainSceneCtrl.refreshAfterSorting("name");
    }
    @FXML

    public void orderByIngredientCount(){
        primaryCtrl.mainSceneCtrl.refreshAfterSorting("ingredient count");
    }

    @FXML
    public void orderByCaloriesIncreasing(){
        primaryCtrl.mainSceneCtrl.refreshAfterSorting("calories increasing");
    }

    @FXML
    public void orderByCaloriesDecreasing(){
        primaryCtrl.mainSceneCtrl.refreshAfterSorting("calories decreasing");
    }


}
