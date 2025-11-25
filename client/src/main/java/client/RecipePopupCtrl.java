package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Recipe;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class RecipePopupCtrl {
    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    public Recipe recipe;

    @FXML
    private Label name;

    @FXML
    private Label ingredients;  // do you guys want it as a list?

    @FXML
    private Label steps;

    @Inject
    public RecipePopupCtrl(PrimaryCtrl primaryCtrl,ServerUtils server) {
        this.server=server;
        this.primaryCtrl = primaryCtrl;
    }
    @FXML
    public void seeNutrionalValues(){
        return;
    }
    @FXML
    public void download(){
        return;
    }
    @FXML
    public void goBack(){
        return;
    }


}
