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

    /**
     * Example: add a hardcoded item for now.
     * Later you can build a proper string from the selected recipe ingredient.
     */
    @FXML
    public void addExampleIngredientToShoppingList() {
        primaryCtrl.addIngredientToShoppingList("100g Flour (from recipe)");
        primaryCtrl.showShoppingList();
    }
}
