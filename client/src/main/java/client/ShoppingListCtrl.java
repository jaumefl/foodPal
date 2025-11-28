package client;

import com.google.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class ShoppingListCtrl {

    private final PrimaryCtrl primaryCtrl;

    @FXML
    private ListView<String> shoppingListView;

    @FXML
    private TextField manualItemField;

    @Inject
    public ShoppingListCtrl(PrimaryCtrl primaryCtrl) {
        this.primaryCtrl = primaryCtrl;
    }

    /**
     * Called by other controllers (e.g. RecipePopupCtrl) to add an item.
     *
     * @param itemDescription description of the ingredient to add
     */

    public void addItemFromRecipe(String itemDescription) {
        if (itemDescription == null || itemDescription.isBlank()) {
            return;
        }
        shoppingListView.getItems().add(itemDescription);
    }

    @FXML
    private void addManualItem() {
        String text = manualItemField.getText();
        if (text == null || text.isBlank()) {
            return;
        }
        shoppingListView.getItems().add(text);
        manualItemField.clear();
    }

    @FXML
    private void resetList() {
        shoppingListView.getItems().clear();
    }

    @FXML
    private void goBack() {
        // You can decide where "back" goes – main menu is reasonable.
        primaryCtrl.showMainMenu();
    }
}
