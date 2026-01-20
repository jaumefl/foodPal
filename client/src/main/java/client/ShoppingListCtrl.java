package client;

import client.utils.ConfigUtils;
import com.google.inject.Inject;
import commons.Config;
import commons.ShoppingListEntry;
import javafx.fxml.FXML;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class ShoppingListCtrl {

    private final PrimaryCtrl primaryCtrl;
    private final ConfigUtils configUtils;

    @FXML
    private ListView<ShoppingListEntry> shoppingListView;

    @FXML
    private TextField manualItemField;

    @Inject
    public ShoppingListCtrl(PrimaryCtrl primaryCtrl, ConfigUtils configUtils) {
        this.primaryCtrl = primaryCtrl;
        this.configUtils = configUtils;
    }

    @FXML
    public void initialize() {
        setupCellFactory();
        refresh();
    }

    public void refresh() {
        Config config = configUtils.read();
        shoppingListView.getItems().setAll(config.shoppingList);
    }

    private void setupCellFactory() {
        shoppingListView.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(ShoppingListEntry entry, boolean empty) {
                super.updateItem(entry, empty);

                if (empty || entry == null) {
                    setText(null);
                } else {
                    setText(String.format(
                            "%.2f %s %s",
                            entry.amount,
                            entry.unit.toString().toLowerCase(),
                            entry.ingredientName
                    ));
                }
            }
        });
    }

    @FXML
    private void addManualItem() {
        String text = manualItemField.getText();
        if (text == null || text.isBlank()) return;

        Config config = configUtils.read();

        ShoppingListEntry entry = new ShoppingListEntry();
        entry.ingredientName = text;
        entry.amount = 1;
        entry.unit = null;
        entry.recipeId = null;

        config.shoppingList.add(entry);
        configUtils.write(config);

        manualItemField.clear();
        refresh();
    }

    @FXML
    private void resetList() {
        Config config = configUtils.read();
        config.shoppingList.clear();
        configUtils.write(config);
        refresh();
    }

    @FXML
    private void goBack() {
        primaryCtrl.showMainMenu();
    }
}
