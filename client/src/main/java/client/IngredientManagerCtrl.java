package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;

import client.model.RecipeIngredientDraft;
import commons.dto.IngredientDTO;
import commons.Unit;
import commons.dto.IngredientDTO;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class IngredientManagerCtrl {
    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    @FXML
    private ListView<IngredientDTO> ingredientList;

    @FXML
    private TextField amountField;

    @FXML
    private ChoiceBox<Unit> unitChoice;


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
            IngredientDTO selected = ingredientList.getSelectionModel().getSelectedItem();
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
        List<IngredientDTO> ingredients = server.getAllIngredients(); //huh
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
        IngredientDTO selected = ingredientList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            notSelected.setText("Please select an ingredient first!");
            return;
        }

        int amount;
        try {
            amount = Integer.parseInt(amountField.getText());
        } catch (NumberFormatException e) {
            notSelected.setText("Please enter a number!");
            return;
        }

        Unit unit = unitChoice.getValue();
        if (unit == null){
            notSelected.setText("Please select a unit!");
        }

        boolean alreadyAdded = primaryCtrl.currentIngredientsToAdd.stream()
                .anyMatch(i -> i.ingredientId ==  selected.id);
        if (alreadyAdded) {
            notSelected.setText("Already added this ingredient!");
            return;
        }

        RecipeIngredientDraft draft = new RecipeIngredientDraft();
        draft.ingredientId = selected.id;
        draft.ingredientName = selected.name;
        draft.amount = amount;
        draft.unit = unit;

        primaryCtrl.currentIngredientsToAdd.add(draft);
        primaryCtrl.addRecipeCtrl.refreshIngredientsList();

        System.out.println("Added ingredient "+selected.name);
        // I believe this should work. I initialized the ingredients to an empty array just in case.
        notSelected.setText("");
        amountField.clear();
    }

}
