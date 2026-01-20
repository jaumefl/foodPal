package client;

import client.utils.ConfigUtils;
import com.google.inject.Inject;
import commons.Config;
import commons.ShoppingListEntry;
import commons.Unit;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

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

            private final TextField nameField = new TextField();
            private final TextField amountField = new TextField();
            private final ComboBox<Unit> unitBox = new ComboBox<>();
            private final Button saveBtn = new Button("edit");
            private final Button deleteBtn = new Button("delete");

            private final HBox container = new HBox(10);

            {
                unitBox.getItems().setAll(Unit.values());
                amountField.setPrefWidth(70);
                nameField.setPrefWidth(140);

                container.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                container.getChildren().addAll(nameField, amountField, unitBox, saveBtn, deleteBtn);

                saveBtn.setOnAction(e -> saveChanges());
                deleteBtn.setOnAction(e -> deleteItem());
            }

            private void saveChanges() {
                ShoppingListEntry entry = getItem();
                if (entry == null) return;

                try {
                    double amount = Double.parseDouble(amountField.getText().replace(',', '.'));
                    Unit unit = unitBox.getValue();

                    if (unit == null || nameField.getText().isBlank()) {
                        throw new IllegalArgumentException();
                    }

                    entry.ingredientName = nameField.getText();
                    entry.amount = amount;
                    entry.unit = unit;



                    Config config = configUtils.read();

                    int idx = getIndex();
                    config.shoppingList.set(idx, entry);

                    configUtils.write(config);
                    shoppingListView.refresh();

                } catch (Exception e) {
                    new Alert(Alert.AlertType.ERROR, "Invalid values").show();
                }
            }

            private void deleteItem() {
                ShoppingListEntry entry = getItem();
                if (entry == null) return;

                Config config = configUtils.read();
                config.shoppingList.remove(entry);
                configUtils.write(config);

                shoppingListView.getItems().remove(entry);
            }

            @Override
            protected void updateItem(ShoppingListEntry item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    nameField.setText(item.ingredientName);
                    amountField.setText(String.format("%.2f", item.amount));
                    unitBox.setValue(item.unit);
                    setGraphic(container);
                }
            }
        });
    }

    @FXML
    private void addManualItem() {

    }

    @FXML
    private void resetList() {
        Config config = configUtils.read();
        config.shoppingList.clear();
        configUtils.write(config);
        shoppingListView.getItems().clear();
    }


    @FXML
    private void goBack() {
        primaryCtrl.showMainMenu();
    }
}
