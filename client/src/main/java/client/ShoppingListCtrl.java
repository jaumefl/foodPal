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
        primaryCtrl.showMainMenu();
    }

    // For RecipePopupCtrl
    public void addItemFromRecipe(String item) {
        if (item != null && !item.isBlank()) {
            shoppingListView.getItems().add(item);
        }
    }
}
