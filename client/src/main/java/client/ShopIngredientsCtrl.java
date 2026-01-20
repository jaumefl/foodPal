package client;

import client.utils.ConfigUtils;
import client.utils.ServerUtils;
import commons.Config;
import commons.ShoppingListEntry;
import commons.Unit;
import commons.dto.RecipeDTO;
import commons.dto.RecipeIngredientDTO;
import commons.dto.ShoppingListItemDTO;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class ShopIngredientsCtrl {

    @FXML
    private ListView<RecipeIngredientDTO> ingredientListView;


    private RecipeDTO currentRecipe;
    private final ConfigUtils configUtils;

    private PrimaryCtrl primaryCtrl;


    @Inject
    public ShopIngredientsCtrl(ConfigUtils configUtils, PrimaryCtrl primaryCtrl) {
        this.configUtils = configUtils;
        this.primaryCtrl = primaryCtrl;
    }


    @FXML
    public void initialize() {
        setupCellFactory();
    }

    public void setRecipe(RecipeDTO recipe) {
        this.currentRecipe = recipe;

        ingredientListView.getItems().clear();
        ingredientListView.getItems().setAll(recipe.ingredients);
    }


    private void setupCellFactory() {
        ingredientListView.setCellFactory(list -> new ListCell<RecipeIngredientDTO>() {

            private final Label nameLabel = new Label();
            private final TextField amountField = new TextField();
            private final ComboBox<Unit> unitBox = new ComboBox<>();
            private final Button addButton = new Button("Add");

            private final HBox container = new HBox(10);
            {
                container.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                container.getChildren().addAll(nameLabel, amountField, unitBox, addButton);
            }


            {
                amountField.setPrefWidth(70);
                unitBox.getItems().setAll(Unit.values());

                addButton.setOnAction(e -> addToShoppingList());
            }

            private void addToShoppingList() {
                RecipeIngredientDTO ingredient = getItem();
                if (ingredient == null) return;

                double amount = Double.parseDouble(amountField.getText().replace(',', '.'));
                Unit unit = unitBox.getValue();

                Config config = configUtils.read();

                ShoppingListEntry entry = new ShoppingListEntry();
                entry.ingredientName = ingredient.name;
                entry.amount = amount;
                entry.unit = unit;
                entry.recipeId = currentRecipe.id;

                config.shoppingList.add(entry);
                configUtils.write(config);

                addButton.setDisable(true);
                addButton.setText("✓");
            }


            @Override
            protected void updateItem(RecipeIngredientDTO ingredient, boolean empty) {
                super.updateItem(ingredient, empty);
                setPrefHeight(40);
                if (empty || ingredient == null) {
                    setGraphic(null);
                } else {
                    nameLabel.setText(ingredient.name);
                    amountField.setText(String.format("%.2f", ingredient.amount));
                    unitBox.setValue(ingredient.unit);
                    addButton.setDisable(false);
                    addButton.setText("Add");
                    setGraphic(container);
                }
            }
        });
    }

    @FXML
    private void close() {
        ((Stage) ingredientListView.getScene().getWindow()).close();
    }
}
