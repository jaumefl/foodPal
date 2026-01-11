package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Ingredient;
import commons.Recipe_Ingredient;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.List;

public class IngredientManagerCtrl {
    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    @FXML
    private ListView<Ingredient> ingredientList;


    @FXML private Label nameLabel;
    @FXML private Label proteinLabel;
    @FXML private Label fatLabel;
    @FXML private Label descriptionLabel;
    @FXML private Label locationLabel;
    @FXML private Label carbsLabel;
    @FXML private Label caloriesLabel;
    @FXML private Label notSelected;

    @FXML private CheckBox veganCheck;
    @FXML private CheckBox vegetarianCheck;
    @FXML private CheckBox allergenCheck;

    /**
     * constructor
     * @param primaryCtrl to change between stages.
     * @param server to interact with server.
     */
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
                carbsLabel.setText("Carbs per 100g: "+String.valueOf(selected.carbs));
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
        Ingredient selected = ingredientList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            notSelected.setText("Please select an ingredient first!");
            return;
        }

        notSelected.setText(""); // clear error
        if(primaryCtrl.currentRecipeToAdd.ingredients.contains(selected)){
            notSelected.setText("Already added this!");
            return;
        }

        primaryCtrl.currentRecipeToAdd.ingredients.add(
                new Recipe_Ingredient(null, selected, 0, null)
        );
        primaryCtrl.addRecipeCtrl.refreshIngredientsList();

        System.out.println("Added ingredient "+selected.name);
        // I believe this should work. I initialized the ingredients to an empty array just in case.
    }

}
