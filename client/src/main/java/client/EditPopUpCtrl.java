package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Recipe;
import commons.Ingredient;
import javafx.fxml.FXML;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class EditPopUpCtrl {

    @FXML
    private TextField nameField;

    @FXML
    private TextArea stepsField;

    @FXML
    private ListView<Ingredient> ingredientsList;

    private Recipe recipe;          // the recipe currently being edited
    private Stage popupStage;       // popup window
    private PrimaryCtrl primary;    // reference to main controller
    private ServerUtils server;     // injected server utils

    @Inject
    public EditPopUpCtrl(PrimaryCtrl primary, ServerUtils server) {
        this.primary = primary;
        this.server = server;
    }
    public void setStage(Stage stage) {
        this.popupStage = stage;
    }

    public Stage getStage() {
        return this.popupStage;
    }

    /**
     * Loads the recipe into the edit window.
     *
     * @param r the recipe to edit
     */
    public void loadRecipe(Recipe r) {
        this.recipe = r;

        nameField.setText(r.name);
        stepsField.setText(String.join("\n", r.steps));
        ingredientsList.getItems().setAll(r.ingredients);
    }

    /** Save edited values */
    @FXML
    public void Edit() {

        // update recipe object
        recipe.name = nameField.getText();

        recipe.steps = new ArrayList<>(
                List.of(stepsField.getText().split("\n"))
        );

        recipe.ingredients = new ArrayList<>(ingredientsList.getItems());

        try {
            server.updateRecipe(recipe.id, recipe);
            System.out.println("Recipe updated!");

            // refresh main recipe list
            primary.mainSceneCtrl.refreshRecipes("");
            primary.recipePopupCtrl.setRecipe(recipe);


            // close popup
            popupStage.close();

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error updating recipe: " + e.getMessage());
        }
    }

    @FXML
    public void cancel() {
        popupStage.close();
    }

    @FXML
    public void SaveAndAdd() {
        popupStage.close();
    }
    @FXML
    public void AddIngredients() {
        primary.openIngredientEditorForRecipe(recipe);
    }


    @FXML
    public void initialize() {
        ingredientsList.setCellFactory(list -> new IngredientCell());
    }



    // don't know if when we need it later
    private class IngredientCell extends ListCell<Ingredient> {

        private final javafx.scene.control.Button deleteBtn = new javafx.scene.control.Button("-");
        private final javafx.scene.layout.HBox layout = new javafx.scene.layout.HBox(10);

        public IngredientCell() {
            deleteBtn.setOnAction(e -> {
                Ingredient ing = getItem();
                if (ing != null) {
                    ingredientsList.getItems().remove(ing);
                }
            });

            layout.getChildren().addAll(deleteBtn);
        }

        @Override
        protected void updateItem(Ingredient ing, boolean empty) {
            super.updateItem(ing, empty);

            if (empty || ing == null) {
                setGraphic(null);
                setText(null);
            } else {
                setText(ing.name);
                setGraphic(layout);
            }
        }
    }
}
