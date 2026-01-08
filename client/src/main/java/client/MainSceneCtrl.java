package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Recipe;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainSceneCtrl {

    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    //Field for recipe search
    @FXML
    private TextField searchField;

    //Shown recipes in the app
    @FXML
    private ListView<String> recipeList;

    //Inherits from all recipes.
    private List<Recipe> filteredRecipes;

    //To stop calling server every time, i get everything once, and then refresh it if it gets messed up.
    private List<Recipe> allRecipes;

    @Inject
    public MainSceneCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.server = server;
        this.primaryCtrl = primaryCtrl;
    }


    @FXML
    public void goToUserManagement() {
        System.out.println("Going to user manager");
        primaryCtrl.showUserManagerScene();
    }


    /**
     * Initializes the list view in the fxml files and details what happens when one clicks on recipe.
     */
    @FXML
    public void initialize() {
        System.out.println("MainSceneCtrl initialized!");

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            refreshRecipes(newValue);
        });
        refreshAllRecipes();
        refreshFilteredRecipes();
        render(filteredRecipes);
        // Open popup when selecting a recipe
        recipeList.setOnMouseClicked(e -> {
            String selected = recipeList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                System.out.println("Clicked recipe: " + selected);
                // TODO: open popup
            }
        });
    }


    public void bigRefresh() {
        refreshAllRecipes();
        refreshFilteredRecipes();
        render(filteredRecipes);
    }


    public void refreshAllRecipes() {
        allRecipes = server.getAllRecipes("");
    }

    public void refreshFilteredRecipes() {
        filteredRecipes = new ArrayList<>(allRecipes);
    }

    private void render(List<Recipe> recipes) {
        recipeList.getItems().clear();
        for (Recipe r : recipes) {
            String creator = (r.createdBy != null) ? r.createdBy.username : "Unknown";
            recipeList.getItems().add(r.name + "  (by " + creator + ")");
        }
    }


    /**
     * Refreshes recipes each time a new one is added.
     *
     * @param query filters list by terms (each term is separated by space)
     */
    public void refreshRecipes(String query) {
        // loads recipe names.
        System.out.println("Refreshing recipes with query: " + query);
        String q = query == null ? "" : query.trim().toLowerCase();
        List<Recipe> recipes = filteredRecipes.stream().filter(x-> x.getName() != null &&
                                                                            x.getName().toLowerCase().startsWith(q))
                        .toList();
        System.out.println("REFRESHING RECIPES CALLED");

        render(recipes);
    }

    /**
     * Sort the lists by what the user chooses
     *
     * @param query - user's option to sort.
     */
    public void refreshAfterSorting(String query) {
        List<Recipe> recipes = filteredRecipes;
        switch (query.toLowerCase()) {
            case "name":
                System.out.println("Ordering recipes by name");
                Collections.sort(recipes);
                break;
            case "calories increasing":
                System.out.println("Ordering recipes by calories increasing");
                Collections.sort(recipes, Recipe.BY_CALORIES_INC);
                break;
            case "calories decreasing":
                System.out.println("Ordering recipes by calories decreasing");
                Collections.sort(recipes, Recipe.BY_CALORIES_DESC);
                break;
            case "ingredient count":
                System.out.println("Ordering recipes by ingredient count");
                Collections.sort(recipes, Recipe.BY_INGREDIENT_COUNT);
                break;

            default:
                //fix this
                System.out.println("Invalid option");
        }
        recipes.forEach(r -> System.out.println(r.name));

        render(recipes);
    }



    public void refreshFilterByCalories(Integer min, Integer max) {
        List<Recipe> recipes = filteredRecipes.stream().filter(x -> x.getCalories() >= min && x.getCalories() <=max ).toList();
        render(recipes);
    }



    /**
     * opens recipe FXML for the purpose of adding one.
     */
    @FXML
    public void AddRecipe() {
        System.out.println("adding recipe");
        primaryCtrl.showAddRecipe();
    }

    @FXML
    public void Order() {
        System.out.println("Ordering the list of recipes.");
        primaryCtrl.showOrder();
    }
    @FXML
    public void Filter(){
        System.out.println("Filtering recipes");
        primaryCtrl.showFilter();
    }


}