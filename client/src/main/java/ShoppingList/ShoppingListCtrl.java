package ShoppingList;

import client.PrimaryCtrl;
import client.utils.ConfigUtils;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Config;
import commons.ShoppingListEntry;
import commons.Unit;
import commons.dto.UnitDTO;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.concurrent.Task;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShoppingListCtrl {

    private final PrimaryCtrl primaryCtrl;
    private final ConfigUtils configUtils;
    private final ServerUtils server;
    private final Map<Long, String> recipeNameById = new HashMap<>();
    private List<UnitDTO> units;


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
        units = server.getAllUnits();
        setupShoppingCellFactory();
        setupPantryCellFactory();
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
        pantryListView.getItems().setAll(config.pantryList);
        shoppingListView.getItems().setAll(config.shoppingList);
    }

    private Unit toUnit(UnitDTO dto) {
        if (dto == null) return null;
        Unit u = new Unit();
        u.id = dto.id;
        u.name = dto.name;
        u.gramsFactor = dto.gramsFactor;
        return u;
    }

    private UnitDTO findUnitDTO(Unit unit) {
        if (unit == null || units == null) return null;

        if (unit.id != 0) {
            for (UnitDTO u : units) {
                if (u != null && u.id == unit.id) return u;
            }
        }

        if (unit.name != null) {
            for (UnitDTO u : units) {
                if (u != null && u.name != null && u.name.equalsIgnoreCase(unit.name)) return u;
            }
        }

        return null;
    }

    private boolean sameUnit(Unit a, Unit b) {
        if (a == null || b == null) return false;
        if (a.id != 0 && b.id != 0) return a.id == b.id;
        if (a.name == null || b.name == null) return false;
        return a.name.equalsIgnoreCase(b.name);
    }

    private void setupShoppingCellFactory() {
        shoppingListView.setCellFactory(list -> new ListCell<>() {

            private final Label displayLabel = new Label();   // shows "Ingredient (Recipe)" or just "Ingredient"
            private final TextField amountField = new TextField();
            private final ComboBox<UnitDTO> unitBox = new ComboBox<>();
            private final Button saveBtn = new Button("Save");
            private final Button deleteBtn = new Button("Delete");
            private final Button toPantryBtn = new Button("to Pantry");

            private final HBox container = new HBox(10);

            {
                if (units != null) unitBox.getItems().setAll(units);

                unitBox.setCellFactory(lv -> new ListCell<>() {
                    @Override
                    protected void updateItem(UnitDTO item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty || item == null ? null : item.name);
                    }
                });

                unitBox.setButtonCell(new ListCell<>() {
                    @Override
                    protected void updateItem(UnitDTO item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty || item == null ? null : item.name);
                    }
                });

                amountField.setPrefWidth(70);

                container.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                container.getChildren().addAll(displayLabel, amountField, unitBox, saveBtn, deleteBtn, toPantryBtn);

                saveBtn.setOnAction(e -> saveChanges());
                deleteBtn.setOnAction(e -> deleteItem());
                toPantryBtn.setOnAction(e -> moveToPantry());
            }

            private void saveChanges() {
                ShoppingListEntry entry = getItem();
                if (entry == null) return;

                try {
                    entry.amount = Double.parseDouble(amountField.getText().replace(',', '.'));

                    UnitDTO picked = unitBox.getValue();
                    if (picked == null) throw new IllegalArgumentException();
                    entry.unit = toUnit(picked);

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

                // Remove from shopping list
                config.shoppingList.remove(entry);

                String nameKey = entry.ingredientName.trim().toLowerCase();
                Unit unit = entry.unit;

                // Try to find an existing pantry entry
                ShoppingListEntry existing = null;
                for (ShoppingListEntry p : config.pantryList) {
                    if (p.ingredientName != null && sameUnit(p.unit, unit) && p.ingredientName.trim().toLowerCase().equals(nameKey)) {
                        existing = p;
                        break;
                    }
                }

                if (existing != null) {
                    // Merge amounts
                    existing.amount += entry.amount;
                } else {
                    // Create new pantry entry
                    ShoppingListEntry pantryEntry = new ShoppingListEntry();
                    pantryEntry.ingredientName = entry.ingredientName;
                    pantryEntry.amount = entry.amount;
                    pantryEntry.unit = entry.unit;
                    pantryEntry.recipeId = null;

                    config.pantryList.add(pantryEntry);
                }

                configUtils.write(config);
                refresh();
            }

            private void deleteItem() {
                int idx = getIndex();
                if (idx < 0) return;

                Config config = configUtils.read();
                if (idx >= 0 && idx < config.shoppingList.size()) {
                    config.shoppingList.remove(idx);
                    configUtils.write(config);
                }
                shoppingListView.getItems().remove(idx);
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
                unitBox.setValue(findUnitDTO(item.unit));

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


    private void setupPantryCellFactory() {
        pantryListView.setCellFactory(list -> new ListCell<>() {

            private final Label label = new Label();
            private final TextField amountField = new TextField();
            private final ComboBox<UnitDTO> unitBox = new ComboBox<>();
            private final Button deleteBtn = new Button("delete");
            private final Button saveBtn = new Button("Save");

            private final HBox container = new HBox(10);

            {
                if (units != null) unitBox.getItems().setAll(units);

                unitBox.setCellFactory(lv -> new ListCell<>() {
                    @Override
                    protected void updateItem(UnitDTO item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty || item == null ? null : item.name);
                    }
                });

                unitBox.setButtonCell(new ListCell<>() {
                    @Override
                    protected void updateItem(UnitDTO item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty || item == null ? null : item.name);
                    }
                });

                amountField.setPrefWidth(70);

                container.getChildren().addAll(
                        label, amountField, unitBox, deleteBtn
                );

                deleteBtn.setOnAction(e -> deleteFromPantry());
                container.getChildren().add(saveBtn);
                saveBtn.setOnAction(e -> savePantry());

            }

            private void deleteFromPantry() {
                int idx = getIndex();
                if (idx < 0) return;

                Config config = configUtils.read();

                if (idx >= 0 && idx < config.pantryList.size()) {
                    config.pantryList.remove(idx);
                    configUtils.write(config);
                }

                refresh();
            }


            private void savePantry() {
                ShoppingListEntry entry = getItem();
                if (entry == null) return;

                try {
                    entry.amount = Double.parseDouble(amountField.getText().replace(',', '.'));

                    UnitDTO picked = unitBox.getValue();
                    if (picked == null) throw new IllegalArgumentException();
                    entry.unit = toUnit(picked);

                    Config config = configUtils.read();
                    int idx = getIndex();
                    if (idx >= 0 && idx < config.pantryList.size()) {
                        // Keep ingredientName + recipeId as-is; only update amount/unit
                        ShoppingListEntry stored = config.pantryList.get(idx);
                        stored.amount = entry.amount;
                        stored.unit = entry.unit;
                        configUtils.write(config);
                    }

                    pantryListView.refresh();

                } catch (Exception e) {
                    new Alert(Alert.AlertType.ERROR, "Invalid values").show();
                }
            }

            @Override
            protected void updateItem(ShoppingListEntry item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }
                label.setText(item.ingredientName);
                amountField.setText(String.format("%.2f", item.amount));
                unitBox.setValue(findUnitDTO(item.unit));

                setGraphic(container);
            }
        });
    }

    @FXML
    private void downloadShopping() {
        downloadList("shopping.txt", configUtils.read().shoppingList, true);
    }

    @FXML
    private void downloadPantry() {
        downloadList("pantry.txt", configUtils.read().pantryList, false);
    }

//    @FXML
//    private void addManualItem() {
//
//    }

    @FXML
    private void resetShopping() {
        Config config = configUtils.read();
        config.shoppingList.clear();
        configUtils.write(config);
        shoppingListView.getItems().clear();
    }

    @FXML
    private void resetPantry() {
        Config config = configUtils.read();
        config.pantryList.clear();
        configUtils.write(config);
        pantryListView.getItems().clear();
    }


    @FXML
    private void goBack() {
        primaryCtrl.showMainMenu();
    }

    private void downloadList(String filename, java.util.List<ShoppingListEntry> list, boolean showRecipe) {

        if (list.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION, "List is empty").show();
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setInitialFileName(filename);
        String userHome = System.getProperty("user.home");
        File downloadsDir = new File(userHome, "Downloads");
        if (downloadsDir.exists()) {
            chooser.setInitialDirectory(downloadsDir);
        }

        File file = chooser.showSaveDialog(shoppingListView.getScene().getWindow());
        if (file == null) return;

        try (PrintWriter w = new PrintWriter(file)) {
            for (ShoppingListEntry e : list) {
                String unitName = (e.unit == null || e.unit.name == null) ? "" : e.unit.name;
                String line = e.ingredientName + " - " + e.amount + " " + unitName;

                if (showRecipe && e.recipeId != null) {
                    try {
                        line += " (" + server.getRecipeById(e.recipeId).name + ")";
                    } catch (Exception ignored) {}
                }
                w.println(line);
            }
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Failed to save").show();
        }
    }

    @FXML
    private void add(){
        primaryCtrl.showAddShoppingAndPantry();
    }
}
