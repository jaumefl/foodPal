package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Ingredient;
import commons.Recipe;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.List;

public class AddRecipeCtrl {
    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    @FXML
    private TextField nameField;

    @FXML
    private TextArea stepsField;

    @FXML
    private ListView<Ingredient> ingredientsList;

    @Inject
    public AddRecipeCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.server = server;
        this.primaryCtrl = primaryCtrl;
    }

    /**
     * opens recipie FXML for the purpose of adding one.
     */
    @FXML
    public void GoToMain() {
        System.out.println("go to main");
        primaryCtrl.showMainMenu();
    }

    @FXML
    public void AddIngredient() {
        System.out.println("add ingredients");
        primaryCtrl.showIngredientManager();
    }

    @FXML
    public void Save() {

        String name = nameField.getText();
        String steps = stepsField.getText();

        if (steps.isBlank()) {
            System.out.println("Step field is blank!");
            return;
        }

        if (name.isBlank()) {
            System.out.println("Recipe has no name.");
            return;
        }

        List<Ingredient> ingredients = primaryCtrl.currentRecipeToEdit.ingredients;

        Recipe recipe = new Recipe(
                name,
                new ArrayList<>(),       // cooking tools empty for now
                ingredients,
                new ArrayList<>(List.of(steps)),
                primaryCtrl.loggedInUser
        );

        // Maintain both sides of ManyToMany
        for (Ingredient ing : ingredients) {
            if (!ing.recipes.contains(recipe)) {
                ing.recipes.add(recipe);
            }
        }

        try {
            server.addRecipe(recipe);
            System.out.println("Recipe saved!");
            primaryCtrl.mainSceneCtrl.refreshRecipes("");
        } catch (Exception e) {
            System.out.println("Error saving recipe: " + e.getMessage());
        }
    }



    /**
     * opens recipie FXML for the purpose of adding one.
     */
    @FXML
    public void GoToMain(){
        System.out.println("go to main");
        primaryCtrl.showMainMenu();
    }
    @FXML
    public void AddIngredient(){
        System.out.println("add ingredients");
        primaryCtrl.showIngredientManager();
    }


    @FXML
    public void initialize() {
        ingredientsList.getItems().setAll(primaryCtrl.currentRecipeToEdit.ingredients);
    }

    public void refreshIngredientsList() {
        ingredientsList.getItems().setAll(primaryCtrl.currentRecipeToEdit.ingredients);
    }

}
