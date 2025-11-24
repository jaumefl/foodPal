package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import javafx.fxml.FXML;

public class IngredientManagerCtrl {
    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    @Inject
    public IngredientManagerCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.server=server;
        this.primaryCtrl = primaryCtrl;
    }

    /**
     * Goes back
     */
    @FXML
    public void goBack(){
        System.out.println("Going to add recipe.");
        primaryCtrl.showAddRecipe();
    }

    /**
     * Button to add Ingredient
     */
    @FXML
    public void addIngredient(){
        System.out.println("adding ingredient");
        primaryCtrl.showAddIngredient();
    }
}
