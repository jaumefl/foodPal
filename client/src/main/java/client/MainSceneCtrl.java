package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;

import commons.Recipe;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.List;

public class MainSceneCtrl {

    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    //Field for recipe search
    @FXML
    private TextField searchField;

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

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            refreshRecipes(newValue);
        });

        refreshRecipes("");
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
     * @param query filters list by terms (each term is separated by space)
     */
    public void refreshRecipes(String query) {
        // loads recipe names.
        System.out.println("Refreshing recipes with query: " + query);
        List<Recipe> recipes = server.getAllRecipes(query);
        recipeList.getItems().setAll(recipes);
//        recipeList.getItems().clear();
//        for (Recipe r : recipes) {
//            String creator = (r.createdBy != null) ? r.createdBy.username : "Unknown"; // null check for future guest login implementations due to project criteria.
//            recipeList.getItems().add(r.name + "  (by " + creator + ")");
//        }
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