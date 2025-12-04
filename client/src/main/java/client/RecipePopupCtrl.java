package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import javafx.fxml.FXML;

public class RecipePopupCtrl {

    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    @Inject
    public RecipePopupCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.server = server;
        this.primaryCtrl = primaryCtrl;
    }

    // ADDED FOR SHOPPING LIST FEATURE
    @FXML
    public void addExampleIngredientToShoppingList() {
        // You can change the string to pass real ingredient data later
        primaryCtrl.addIngredientToShoppingList("Example ingredient");
        System.out.println("Added item to shopping list from popup");
    }
}
