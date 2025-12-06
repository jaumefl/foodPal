package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Recipe;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.util.Collections;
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
    private ListView<String> recipeList;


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
            String selected = recipeList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                System.out.println("Clicked recipe: " + selected);
                // TODO: open popup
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

        recipeList.getItems().clear();
        for (Recipe r : recipes) {
            String creator = (r.createdBy != null) ? r.createdBy.username : "Unknown"; // null check for future guest login implementations due to project criteria.
            recipeList.getItems().add(r.name + "  (by " + creator + ")");
        }
    }


    /**
     * Sort the lists by what the user chooses
     * @param query - user's option to sort.
     */
    public void refreshAfterSorting(String query) {
        List<Recipe> recipes = server.getAllRecipes(query);
        switch(query) {
            case "name":
                Collections.sort(recipes);
                break;
            case "calories increasing":
                Collections.sort(recipes, Recipe.BY_CALORIES_INC);
                break;
            case "calories decreasing":
                Collections.sort(recipes, Recipe.BY_CALORIES_DESC);
                break;
            case "ingredient count":
                Collections.sort(recipes, Recipe.BY_INGREDIENT_COUNT);
                break;

            default:
                //fix this
                System.out.println("Invalid option");
        }

        recipeList.getItems().clear();
        for (Recipe r : recipes) {
            String creator = (r.createdBy != null) ? r.createdBy.username : "Unknown"; // null check for future guest login implementations due to project criteria.
            recipeList.getItems().add(r.name + "  (by " + creator + ")");
        }
    }

    public void refreshAfterFiltering(String query){
        if(query.equals("calories")){
            Integer amount = 0;
            //FIX ME
            refreshFilterByCalories(amount);
        }
    }

    public void refreshFilterByCalories(Integer amount){
        List<Recipe> recipesAll = server.getAllRecipes("");
        List<Recipe> recipes = recipesAll.stream().filter(x -> x.getCalories() <= amount).toList();
        recipeList.getItems().clear();
        for (Recipe r : recipes) {
            String creator = (r.createdBy != null) ? r.createdBy.username : "Unknown"; // null check for future guest login implementations due to project criteria.
            recipeList.getItems().add(r.name + "  (by " + creator + ")");
        }
    }

    /**
     * opens recipe FXML for the purpose of adding one.
     */
    @FXML
    public void AddRecipe(){
        System.out.println("adding recipe");
        primaryCtrl.showAddRecipe();
    }

    @FXML
    public void Order(){
        System.out.println("Ordering the list of recipes.");
        primaryCtrl.showOrder();
    }


}