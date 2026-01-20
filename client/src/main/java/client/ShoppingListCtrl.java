package client;

import client.utils.ConfigUtils;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Config;
import commons.ShoppingListEntry;
import commons.Unit;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.concurrent.Task;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

public class ShoppingListCtrl {

    private final PrimaryCtrl primaryCtrl;
    private final ConfigUtils configUtils;
    private final ServerUtils server;
    private final Map<Long, String> recipeNameById = new HashMap<>();


    @FXML
    private ListView<ShoppingListEntry> shoppingListView;

    @FXML
    private ListView<ShoppingListEntry> pantryListView;

    @FXML
    private TextField manualItemField;

    @Inject
    public ShoppingListCtrl(PrimaryCtrl primaryCtrl, ConfigUtils configUtils, ServerUtils server) {
        this.primaryCtrl = primaryCtrl;
        this.configUtils = configUtils;
        this.server = server;
    }

    @FXML
    public void initialize() {
        setupCellFactory();
        refresh();
    }

    public void refresh() {
        Config config = configUtils.read();
        recipeNameById.clear();

        for (ShoppingListEntry entry : config.shoppingList) {
            if (entry.recipeId == null) continue;

            try {
                String name = server.getRecipeById(entry.recipeId).name;
                recipeNameById.put(entry.recipeId, name);
            } catch (Exception e) {

            }
        }
        shoppingListView.getItems().setAll(config.shoppingList);
    }



    private void setupCellFactory() {
        shoppingListView.setCellFactory(list -> new ListCell<>() {

            private final Label displayLabel = new Label();   // shows "Ingredient (Recipe)" or just "Ingredient"
            private final TextField amountField = new TextField();
            private final ComboBox<Unit> unitBox = new ComboBox<>();
            private final Button saveBtn = new Button("Save");
            private final Button deleteBtn = new Button("Delete");
            private final Button toPantryBtn = new Button("to Pantry");

            private final HBox container = new HBox(10);

            {
                unitBox.getItems().setAll(Unit.values());
                amountField.setPrefWidth(70);

                container.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                container.getChildren().addAll(displayLabel, amountField, unitBox, saveBtn, deleteBtn);

                saveBtn.setOnAction(e -> saveChanges());
                deleteBtn.setOnAction(e -> deleteItem());
                toPantryBtn.setOnAction(e -> moveToPantry());
            }

            private void saveChanges() {
                ShoppingListEntry entry = getItem();
                if (entry == null) return;

                try {
                    entry.amount = Double.parseDouble(amountField.getText().replace(',', '.'));
                    entry.unit = unitBox.getValue();

                    if (entry.unit == null) throw new IllegalArgumentException();

                    Config config = configUtils.read();
                    int idx = getIndex();
                    if (idx >= 0 && idx < config.shoppingList.size()) {
                        // Keep ingredientName + recipeId as-is; only update amount/unit
                        ShoppingListEntry stored = config.shoppingList.get(idx);
                        stored.amount = entry.amount;
                        stored.unit = entry.unit;
                        configUtils.write(config);
                    }

                    shoppingListView.refresh();

                } catch (Exception e) {
                    new Alert(Alert.AlertType.ERROR, "Invalid values").show();
                }
            }
            private void moveToPantry() {
                ShoppingListEntry entry = getItem();
                if (entry == null) return;

                Config config = configUtils.read();
                config.shoppingList.remove(entry);

                entry.recipeId = null; // IMPORTANT
                config.pantryList.add(entry);

                configUtils.write(config);
                refresh();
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
                    return;
                }

                // Fill editable fields
                amountField.setText(String.format("%.2f", item.amount));
                unitBox.setValue(item.unit);

                // Start with ingredient only (always safe)
                displayLabel.setText(item.ingredientName);

                // If recipeId is null → do NOT show recipe part
                if (item.recipeId == null) {
                    setGraphic(container);
                    return;
                }

                // Fetch recipe name via server call (async so UI doesn't crash/freeze)
                long recipeId = item.recipeId;

                Task<String> fetchName = new Task<>() {
                    @Override
                    protected String call() {
                        // IMPORTANT: this must be a GET endpoint that exists
                        return server.getRecipeById(recipeId).name;
                    }
                };

                fetchName.setOnSucceeded(ev -> {
                    String recipeName = fetchName.getValue();

                    // Only update if this cell is still showing the same item
                    ShoppingListEntry current = getItem();
                    if (current != null && current.recipeId != null && current.recipeId == recipeId) {
                        displayLabel.setText(current.ingredientName + " (" + recipeName + ")");
                    }
                });

                fetchName.setOnFailed(ev -> {
                    // Recipe deleted / not found / wrong endpoint → show ingredient only
                    ShoppingListEntry current = getItem();
                    if (current != null && current.recipeId != null && current.recipeId == recipeId) {
                        displayLabel.setText(current.ingredientName);
                    }
                });

                new Thread(fetchName).start();

                setGraphic(container);
            }
        });
    }

//    @FXML
//    private void addManualItem() {
//
//    }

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

    @FXML
    private void downloadShoppingList() {
        Config config = configUtils.read();

        if (config.shoppingList.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION, "Shopping list is empty").show();
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Shopping List");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text file (*.txt)", "*.txt")
        );
        fileChooser.setInitialFileName("shopping-list.txt");

        File file = fileChooser.showSaveDialog(
                shoppingListView.getScene().getWindow()
        );

        if (file == null) return;

        try (PrintWriter writer = new PrintWriter(file)) {
            for (ShoppingListEntry entry : config.shoppingList) {

                String line = entry.ingredientName +
                        " - " + entry.amount + " " + entry.unit;

                if (entry.recipeId != null) {
                    try {
                        String recipeName =
                                server.getRecipeById(entry.recipeId).name;
                        line += " (from " + recipeName + ")";
                    } catch (Exception ignored) {
                        // recipe deleted → ignore
                    }
                }

                writer.println(line);
            }
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Failed to save file").show();
        }
    }

}
