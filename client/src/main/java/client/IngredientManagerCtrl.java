package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Ingredient;
import commons.Recipe;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.List;

public class IngredientManagerCtrl {
    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    @FXML
    private ListView<Ingredient> ingredientList; // changed this, could be too long? I have no idea.


    @FXML private Label nameLabel;
    @FXML private Label proteinLabel;
    @FXML private Label fatLabel;
    @FXML private Label fiberLabel;
    @FXML private Label caloriesLabel;

    @FXML private CheckBox veganCheck;
    @FXML private CheckBox vegetarianCheck;
    @FXML private CheckBox allergenCheck;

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

        ingredientList.setOnMouseClicked(e -> {
            Ingredient selected = ingredientList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                System.out.println(selected.name);
            }
        });
    }

    private List<Ingredient> ingredients;

    /**
     * Refreshes list view and makes ingredient pairs.
     */

    public void refreshIngredients() {
        List<Ingredient> ingredients = server.getAllIngredients();
        ingredientList.getItems().setAll(ingredients);

    }

}
