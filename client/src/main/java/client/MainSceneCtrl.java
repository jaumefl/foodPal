package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Ingredient;
import commons.Recipe;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;

import java.util.ArrayList;
import java.util.List;

public class MainSceneCtrl {

    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;
    @Inject
    public MainSceneCtrl(PrimaryCtrl primaryCtrl,ServerUtils server) {
        this.server=server;
        this.primaryCtrl = primaryCtrl;
    }



    @FXML
    public void goToUserManagement(){
        System.out.println("Going to user manager");
        primaryCtrl.showUserManagerScene();
    }


    /**
     * Initializes list for recipes.
     */
    @FXML
    private ListView<Recipe> recipeList;


    /**
     * Initializes the list view in the fxml files and details what happens when one clicks on recipe.
     */
    @FXML
    public void initialize() {
        System.out.println("MainSceneCtrl initialized!");
        refreshRecipes();
        // Open popup when selecting a recipe
        recipeList.setOnMouseClicked(e -> {
            Recipe selected = recipeList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                System.out.println("Clicked recipe: " + selected.name);
                primaryCtrl.recipePopupCtrl.recipe=selected;
                primaryCtrl.recipePopupCtrl.setRecipe(selected);
                primaryCtrl.showRecipePopup();
            }
        });
    }

    /**
     * Refreshes recipes each time a new one is added.
     */
    public void refreshRecipes() {
        // loads recipe names.
        System.out.println("Refreshing recipes...");
        List<Recipe> recipes = server.getAllRecipes();
        recipeList.getItems().setAll(recipes);
    }



    /**
     * opens recipe FXML for the purpose of adding one.
     */
    @FXML
    public void AddRecipe(){
        System.out.println("adding recipe");
        primaryCtrl.currentRecipeToEdit=new Recipe("", new ArrayList<>(),new ArrayList<>(),new ArrayList<>(), primaryCtrl.loggedInUser);
        //could have a set method. This will need to be changed once you want to save the current added recipe.
        primaryCtrl.showAddRecipe();
    }



}