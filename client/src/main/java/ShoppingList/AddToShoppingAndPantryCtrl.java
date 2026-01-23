package client.ShoppingList;

import client.PrimaryCtrl;
import client.utils.ConfigUtils;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Config;
import commons.ShoppingListEntry;
import commons.Unit;
import commons.dto.IngredientDTO;
import commons.dto.UnitDTO;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.util.List;

public class AddToShoppingAndPantryCtrl {
    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    @FXML
    private ListView<IngredientDTO> ingredientList;

    @FXML
    private TextField amountField;

    @FXML
    private ChoiceBox<UnitDTO> unitChoice;

    @FXML private Label nameLabel;
    @FXML private Label proteinLabel;
    @FXML private Label fatLabel;
    @FXML private Label descriptionLabel;
    @FXML private Label carbsLabel;
    @FXML private Label caloriesLabel;
    @FXML private Label notSelected;
    private final ConfigUtils configUtils;

    @FXML
    private Button deleteIngredientButton;

    /**
     * constructor
     * @param primaryCtrl to change between stages.
     * @param server to interact with server.
     * @param configUtils to write to local.
     */
    @Inject
    public AddToShoppingAndPantryCtrl(PrimaryCtrl primaryCtrl, ConfigUtils configUtils, ServerUtils server) {
        this.server = server;
        this.configUtils = configUtils;
        this.primaryCtrl = primaryCtrl;
    }

    /**
     * Goes back
     */
    @FXML
    public void goBack() {
        System.out.println("Going to add recipe.");
        primaryCtrl.showShoppingList();
    }

    /**
     * Button to add Ingredient
     */
    @FXML
    public void addIngredient() {
        System.out.println("adding ingredient");
        primaryCtrl.addIngredientCtrl.setThroughShopping(true);
        primaryCtrl.showAddIngredient();
    }

    /**
     * Deletes an ingredient.
     */
    @FXML
    public void deleteIngredient() {
        IngredientDTO selected = ingredientList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            notSelected.setText("Please select an ingredient first!");
            return;
        }

        server.deleteIngredient(selected.id);
        refreshIngredients();
    }

    /**
     * initializes list view with ingredients and when you click on the list view it changes the labels. Very nice.
     *
     */
    @FXML
    public void initialize() {
        System.out.println("ingredient manager initialized!");

        unitChoice.setConverter(new StringConverter<>() {
            @Override
            public String toString(UnitDTO u) {
                return (u == null || u.name == null) ? "" : u.name;
            }

            @Override
            public UnitDTO fromString(String s) {
                return null;
            }
        });

        List<UnitDTO> units = server.getAllUnits();
        unitChoice.getItems().setAll(units);

        UnitDTO defaultUnit = units.stream()
                .filter(u -> u != null && u.name != null && u.name.equalsIgnoreCase("pcs"))
                .findFirst()
                .orElse(units.isEmpty() ? null : units.get(0));
        unitChoice.setValue(defaultUnit);

        refreshIngredients();

        //DTOs should stay as data, and not have a toString
        ingredientList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(IngredientDTO item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.name);
            }
        });

        ingredientList.setOnMouseClicked(e -> {
            IngredientDTO selected = ingredientList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                System.out.println(selected.name);
                nameLabel.setText("Name: " + selected.name);
                carbsLabel.setText("Carbs per 100g: " + String.valueOf(selected.carbs));
                proteinLabel.setText("Protein per 100g: " + String.valueOf(selected.protein));
                fatLabel.setText("Fat per 100g: " + String.valueOf(selected.fat));
                caloriesLabel.setText("Calories per 100g: " + String.valueOf(selected.calories));
                descriptionLabel.setText("Description: " + selected.description);
            }
        });
    }

    /**
     * Refreshes list view and makes ingredient pairs.
     */
    public void refreshIngredients() {
        List<IngredientDTO> ingredients = server.getAllIngredients(); //huh
        ingredientList.getItems().setAll(ingredients);
    }

    private Unit toUnit(UnitDTO dto) {
        if (dto == null) return null;
        Unit u = new Unit(dto.name, dto.gramsFactor);
        u.id = dto.id;
        return u;
    }

    /**
     * Cleans whatever thing you just clicked.
     * @return the thing you clicked or null if you selected nothing or something that was wrong.
     */
    private ShoppingListEntry buildEntryOrNull() {
        IngredientDTO selected = ingredientList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            notSelected.setText("Please select an ingredient first!");
            notSelected.setVisible(true);
            return null;
        }

        try {
            double amount = Double.parseDouble(amountField.getText().replace(',', '.'));
            UnitDTO unitDto = unitChoice.getValue();
            Unit unit = toUnit(unitDto);
            if (unit == null) throw new IllegalArgumentException();

            ShoppingListEntry entry = new ShoppingListEntry();
            entry.ingredientName = selected.name;
            entry.amount = amount;
            entry.unit = unit;
            entry.recipeId = null;

            return entry;

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Invalid amount or unit").show();
            return null;
        }
    }

    private boolean sameUnit(Unit a, Unit b) {
        if (a == null || b == null) return false;
        if (a.id != 0 && b.id != 0) return a.id == b.id;
        if (a.name == null || b.name == null) return false;
        return a.name.equalsIgnoreCase(b.name);
    }

    /**
     * adds to shopping list.
     */
    @FXML
    public void addToShop() {
        ShoppingListEntry entry = buildEntryOrNull();
        if (entry == null) return;

        Config config = configUtils.read();
        if (config.shoppingList == null) {
            config.shoppingList = new java.util.ArrayList<>();
        }

        for (ShoppingListEntry e : config.shoppingList) {
            if (e.recipeId == null
                    && e.ingredientName != null
                    && e.ingredientName.equalsIgnoreCase(entry.ingredientName)
                    && sameUnit(e.unit, entry.unit)) {

                e.amount += entry.amount;
                configUtils.write(config);
                return;
            }
        }

        config.shoppingList.add(entry);
        configUtils.write(config);
    }

    /**
     * Adds to pantry.
     */
    @FXML
    public void addToPantry() {
        ShoppingListEntry entry = buildEntryOrNull();
        if (entry == null) return;

        Config config = configUtils.read();
        if (config.pantryList == null) {
            config.pantryList = new java.util.ArrayList<>();
        }

        for (ShoppingListEntry p : config.pantryList) {
            if (p.ingredientName != null
                    && p.ingredientName.equalsIgnoreCase(entry.ingredientName)
                    && sameUnit(p.unit, entry.unit)) {

                p.amount += entry.amount;
                configUtils.write(config);
                return;
            }
        }
        config.pantryList.add(entry);
        configUtils.write(config);
    }
}
