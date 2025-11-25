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

        String builder = "";
        int idx = 1;
        for (String step : recipe.steps) {
            builder += idx + ". " + step + "\n";
            idx++;
        }
        steps.setText("Steps:\n" + builder);

        String ing = "";
        for (Ingredient i : recipe.ingredients) {
            System.out.println("thing"); // to test
            ing += i.name + ", ";
        }
        if (!ing.isEmpty()) {
            System.out.println("Empty?");//delete later
            ing = ing.substring(0, ing.length() - 2); // remove last comma
        }
        System.out.println(":"+ing + ":"); //delete
        ingredients.setText("Ingredients: " + ing);
    }




}
