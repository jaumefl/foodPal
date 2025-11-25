package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Ingredient;
import commons.Recipe;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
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
    public AddRecipeCtrl(PrimaryCtrl primaryCtrl,ServerUtils server) {
        this.server=server;
        this.primaryCtrl = primaryCtrl;
    }

    @FXML
    public void Save() {
        String name = nameField.getText();
        String steps=stepsField.getText();
        if(steps.isBlank()){
            System.out.println("Step field is blank! Can this be possible? Who knows.");
            return;//Is it possible to have an empty method?
        }


        if (name.isBlank()) {
            System.out.println("Recipe has no name. ");
            return;
        }
        List<Ingredient> ingredients = new ArrayList<>(); //TODO: handle ingredients. Empty List for now.
        Recipe recipe =new Recipe(name, new ArrayList<>(),ingredients,List.of(steps),primaryCtrl.loggedInUser); //TODO: haven't discussed with team how to implement cooking utensils. Add as anonymous?
        try {
            server.addRecipe(recipe);
            System.out.println("Recipe saved!");
            primaryCtrl.mainSceneCtrl.refreshRecipes();
            // I don't think a reset is needed.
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
