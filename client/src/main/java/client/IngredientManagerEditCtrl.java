package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import javafx.stage.Stage;
import commons.Ingredient;
import commons.Recipe;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.List;

public class IngredientManagerEditCtrl {
    private final ServerUtils server;
    private Recipe recipe;
    private PrimaryCtrl primaryCtrl;
    private Stage stage;


    @FXML
    private ListView<Ingredient> ingredientList; // changed this, could be too long? I have no idea.


    @FXML private Label nameLabel;
    @FXML private Label proteinLabel;
    @FXML private Label fatLabel;
    @FXML private Label descriptionLabel;
    @FXML private Label locationLabel;
    @FXML private Label fiberLabel;
    @FXML private Label caloriesLabel;
    @FXML private Label notSelected;

    @FXML private CheckBox veganCheck;
    @FXML private CheckBox vegetarianCheck;
    @FXML private CheckBox allergenCheck;

    @Inject
    public IngredientManagerEditCtrl(PrimaryCtrl primary, ServerUtils server, Recipe recipe) {
        this.primaryCtrl = primary;
        this.server = server;
        this.recipe = recipe;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    @FXML
    public void goBack() {
        stage.close();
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
     * initializes list view with ingredients and when you click on the list view it changes the labels. Very nice.
     *
     */
    @FXML
    public void initialize() {
        System.out.println("ingredient manager initialized!");
        refreshIngredients();

        ingredientList.setOnMouseClicked(e -> {
            Ingredient selected = ingredientList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                System.out.println(selected.name);
                nameLabel.setText("Name: "+selected.name);
                fiberLabel.setText("Fiber per 100g: "+String.valueOf(selected.fiber));
                proteinLabel.setText("Protein per 100g: "+String.valueOf(selected.protein));
                fatLabel.setText("Fat per 100g: "+String.valueOf(selected.fat));
                caloriesLabel.setText("Calories per 100g: "+String.valueOf(selected.calories));

                veganCheck.setSelected(selected.vegan);
                vegetarianCheck.setSelected(selected.vegetarian);
                allergenCheck.setSelected(selected.allergen);

                descriptionLabel.setText("Description: "+selected.description);
                locationLabel.setText("Locations available: "+selected.locations);

            }
        });
    }



    /**
     * Refreshes list view and makes ingredient pairs.
     */

    public void refreshIngredients() {
        List<Ingredient> ingredients = server.getAllIngredients();
        ingredientList.getItems().setAll(ingredients);

    }


    /**
     * If ingredient is selected lets you click on button and eventually will let you add it to recipe. COULD MAKE DISAPPEARING BUTTON but
     * I tried to but couldn't figure it out.
     * addToRecipeButton.setDisable(true);
     *
     * ingredientList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
     *     addToRecipeButton.setDisable(newVal == null);
     * }); something like this in initialize.
     */
    @FXML
    public void addToRecipe() {

    }

}
