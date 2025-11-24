package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Ingredient;
import commons.Recipe;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;

import java.util.List;

public class IngredientManagerCtrl {
    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    @FXML
    private ListView<String> ingredientList;

    @Inject
    public IngredientManagerCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.server=server;
        this.primaryCtrl = primaryCtrl;
    }

    /**
     * Goes back
     */
    @FXML
    public void goBack(){
        System.out.println("Going to add recipe.");
        primaryCtrl.showAddRecipe();
    }

    /**
     * Button to add Ingredient
     */
    @FXML
    public void addIngredient(){
        System.out.println("adding ingredient");
        primaryCtrl.showAddIngredient();
    }

    /**
     * initializes list view with ingredients.
     */
    @FXML
    public void initialize() {
        System.out.println("ingredient manager initialized!");
        refreshIngredients();
    }

    /**
     * Refreshes list view.
     */
    public void refreshIngredients() {
        // loads recipe names.
        System.out.println("Refreshing recipes...");
        List<Ingredient> ingredients = server.getAllIngredients();

        ingredientList.getItems().clear();
        for (Ingredient r : ingredients) {
            ingredientList.getItems().add(r.name);
        }
    }

}
