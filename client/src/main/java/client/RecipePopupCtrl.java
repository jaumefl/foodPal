package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Ingredient;
import commons.Recipe;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.util.ArrayList;

public class RecipePopupCtrl {
    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    public Recipe recipe=new Recipe("", new ArrayList<>(),new ArrayList<>(),new ArrayList<>(), null);

    @FXML
    private Label name;

    @FXML
    private Label ingredients;  // do you guys want it as a list?

    @FXML
    private Label steps;

    @Inject
    public RecipePopupCtrl(PrimaryCtrl primaryCtrl,ServerUtils server) {
        this.server=server;
        this.primaryCtrl = primaryCtrl;
    }
    @FXML
    public void seeNutrionalValues(){
        return;
    }
    @FXML
    public void download(){
        return;
    }

    /**
     * Goes back to main menu.
     */
    @FXML
    public void goBack(){
        this.recipe=new Recipe("", new ArrayList<>(),new ArrayList<>(),new ArrayList<>(), null); // when ya leave you reset the recipe.
        primaryCtrl.showMainMenu();
    }

    public void setRecipe(Recipe recipe) {
        this.recipe = recipe;

        name.setText("Name: " + recipe.name);

        String builder = ""; // this doesn't work as intended
        int idx = 1;
        for (String step : recipe.steps) {
            builder += idx + ". " + step + "\n";
            idx++;
        }
        steps.setText("Steps:\n" + builder);

        String ing = "";
        for (Ingredient i : recipe.ingredients) {

            ing += i.name + ", ";
        }
        if (!ing.isEmpty()) {

            ing = ing.substring(0, ing.length() - 2); // remove last comma
        }

        ingredients.setText("Ingredients: " + ing);
    }


    @FXML
    public void Edit() {
        primaryCtrl.openEditPopup(recipe);

    }

    // need in fxml file
    @FXML
    public void addExampleIngredientToShoppingList() {
        // You can change the string to pass real ingredient data later
        primaryCtrl.addIngredientToShoppingList("Example ingredient");
        System.out.println("Added item to shopping list from popup");
    }


}