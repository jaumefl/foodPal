package client;

import client.utils.ServerUtils;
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


    private ServerUtils server;
    private PrimaryCtrl primaryCtrl;


    @Inject
    public ShopIngredientsCtrl(ServerUtils server, PrimaryCtrl primaryCtrl) {
        this.server = server;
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

                try {
                    double amount = Double.parseDouble(amountField.getText().replace(',', '.'));

                    Unit unit = unitBox.getValue();

                    if (unit == null) {
                        throw new IllegalArgumentException("Select a unit");
                    }

                    ShoppingListItemDTO dto = new ShoppingListItemDTO();
                    dto.userId = primaryCtrl.loggedInUser.id;
                    dto.ingredientId = ingredient.ingredientId; // IMPORTANT
                    dto.ingredientName = ingredient.name;
                    dto.amount = amount;
                    dto.unit = unit;
                    dto.recipeId = currentRecipe.id; // nullable OK

                    server.addShoppingListItem(dto);

                    addButton.setDisable(true);
                    addButton.setText("✓");

                } catch (Exception ex) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setHeaderText("Invalid input");
                    alert.setContentText(ex.getMessage());
                    alert.show();
                }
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
