package ShoppingList;

import client.PrimaryCtrl;
import client.utils.ConfigUtils;
import client.utils.ServerUtils;
import commons.Config;
import commons.ShoppingListEntry;
import commons.Unit;
import commons.dto.RecipeDTO;
import commons.dto.RecipeIngredientDTO;
import commons.dto.UnitDTO;
import jakarta.inject.Inject;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.util.List;
import java.util.Objects;

public class ShopIngredientsCtrl {

    @FXML
    private ListView<RecipeIngredientDTO> ingredientListView;


    private RecipeDTO currentRecipe;
    private final ConfigUtils configUtils;
    private final ServerUtils server;

    private PrimaryCtrl primaryCtrl;
    private final ObservableList<ShoppingListEntry> pendingEntries = javafx.collections.FXCollections.observableArrayList(); //wasn't working and chat told me to do this.
    private List<UnitDTO> units;

    /**
     * Constructor
     * @param configUtils to write to local.
     * @param primaryCtrl to interact with other scenes.
     * @param server to get all the Units.
     */
    @Inject
    public ShopIngredientsCtrl(ConfigUtils configUtils, PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.configUtils = configUtils;
        this.primaryCtrl = primaryCtrl;
        this.server = server;
    }

    /**
     * Sets up cell factorys (defines how each row looks like)
     */
    @FXML
    public void initialize() {
        units = server.getAllUnits();
        setupCellFactory();
    }

    /**
     * Set our recipe to the recipe we opened with.
     * @param recipe recipe.
     */
    public void setRecipe(RecipeDTO recipe) {
        this.currentRecipe = recipe;

        pendingEntries.clear();

        ingredientListView.getItems().setAll(recipe.ingredients);
    }


    private Unit toUnit(UnitDTO dto) {
        if (dto == null) return null;
        Unit u = new Unit();
        u.id = dto.id;
        u.name = dto.name;
        u.gramsFactor = dto.gramsFactor;
        return u;
    }

    private UnitDTO findUnitDTO(Long unitId, String unitName) {
        if (units == null) return null;

        if (unitId != null) {
            for (UnitDTO u : units) {
                if (u != null && u.id == unitId) return u;
            }
        }

        if (unitName != null) {
            for (UnitDTO u : units) {
                if (u != null && u.name != null && u.name.equalsIgnoreCase(unitName)) return u;
            }
        }

        return units.isEmpty() ? null : units.get(0);
    }

    /**
     * Sets up cell factory.
     */
    private void setupCellFactory() {
        ingredientListView.setCellFactory(list -> new ListCell<>() {
            // All buttons.
            private final Label nameLabel = new Label();
            private final TextField amountField = new TextField();
            private final ComboBox<UnitDTO> unitBox = new ComboBox<>();
            private final Button toggleButton = new Button();

            private final HBox container = new HBox(10);

            {
                container.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                container.getChildren().addAll(nameLabel, amountField, unitBox, toggleButton);

                amountField.setPrefWidth(70);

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

                toggleButton.setOnAction(e -> togglePending());
            }

            private void togglePending() {
                RecipeIngredientDTO ingredient = getItem();
                if (ingredient == null || currentRecipe == null) return;

                if (isPending(ingredient)) {
                    removePending(ingredient);
                } else {
                    double amount = Double.parseDouble(amountField.getText().replace(',', '.'));
                    UnitDTO picked = unitBox.getValue();
                    if (picked == null) return;

                    addOrUpdatePending(ingredient, amount, toUnit(picked));
                }

                // Update just this row's button text
                updateButtonState(ingredient);
            }
            // toggles wether were adding or removing recipies.
            private void updateButtonState(RecipeIngredientDTO ingredient) {
                if (isPending(ingredient)) {
                    toggleButton.setText("Remove");
                } else {
                    toggleButton.setText("Add");
                }
            }
            // defines how each row is printed. The text.
            @Override
            protected void updateItem(RecipeIngredientDTO ingredient, boolean empty) {
                super.updateItem(ingredient, empty);

                if (empty || ingredient == null) {
                    setGraphic(null);
                    return;
                }

                nameLabel.setText(ingredient.name);
                amountField.setText(String.format("%.2f", ingredient.amount));
                unitBox.setValue(findUnitDTO(ingredient.unitId, ingredient.unitName));
                updateButtonState(ingredient);
                setGraphic(container);
            }
        });
    }

    private boolean isPending(RecipeIngredientDTO ingredient) {
        return pendingEntries.stream().anyMatch(e ->
                e.ingredientId == ingredient.ingredientId &&
                        Objects.equals(e.recipeId, currentRecipe.id)
        );
    }

    private void addOrUpdatePending(RecipeIngredientDTO ingredient, double amount, Unit unit) {
        // update if already there, else add
        for (ShoppingListEntry e : pendingEntries) {
            if (e.ingredientId == ingredient.ingredientId &&
                    Objects.equals(e.recipeId, currentRecipe.id)) {
                e.amount = amount;
                e.unit = unit;
                e.ingredientName = ingredient.name;
                return;
            }
        }

        ShoppingListEntry entry = new ShoppingListEntry();
        entry.ingredientId = ingredient.ingredientId; // IMPORTANT: add this field to ShoppingListEntry
        entry.ingredientName = ingredient.name;
        entry.amount = amount;
        entry.unit = unit;
        entry.recipeId = currentRecipe.id;

        pendingEntries.add(entry);
    }

    private void removePending(RecipeIngredientDTO ingredient) {
        pendingEntries.removeIf(e ->
                e.ingredientId == ingredient.ingredientId &&
                        Objects.equals(e.recipeId, currentRecipe.id)
        );
    }

    /**
     * Adds all to shopping list.
     */
    @FXML
    private void confirmAddAll() {
        Config config = configUtils.read();
        config.shoppingList.addAll(pendingEntries);
        configUtils.write(config);

        pendingEntries.clear();
        close();
    }

    /**
     * Closes popup.
     */
    @FXML
    private void close() {
        ((Stage) ingredientListView.getScene().getWindow()).close();
    }
}
