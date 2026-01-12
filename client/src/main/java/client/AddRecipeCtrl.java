package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
//import commons.Ingredient;
import commons.Recipe;
import commons.Recipe_Ingredient;
import commons.Unit;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.List;

//import static commons.Unit.PCS;

public class AddRecipeCtrl {
    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    @FXML
    private TextField nameField;

    @FXML
    private TextArea stepsField;

    @FXML
    private ListView<Recipe_Ingredient> ingredientsList;

    /**
     * A constructor
     * @param primaryCtrl this allows for changing between scenes and so on and so forth
     * @param server This allows for you to interact with server
     */
    @Inject
    public AddRecipeCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.server = server;
        this.primaryCtrl = primaryCtrl;
    }

    /**
     * opens recipie FXML for the purpose of adding one.
     */
    @FXML
    public void GoToMain() {
        System.out.println("go to main");
        primaryCtrl.showMainMenu();
    }

    /**
     * Changes scenes to add ingredients.
     */
    @FXML
    public void addIngredient() {
        System.out.println("add ingredients");
        primaryCtrl.showIngredientManager();
    }


    /**
     * A button that saves the recipe onto the server.
     */
    @FXML
    public void Save() {

        String name = nameField.getText();
        String steps = stepsField.getText();

        if (steps.isBlank()) {
            System.out.println("Step field is blank!");
            return;
        }


        if (name.isBlank()) {
            System.out.println("Recipe has no name.");
            return;
        }


        Recipe recipe = new Recipe(
                name,
                new ArrayList<>(),       // cooking tools empty for now
                new ArrayList<>(List.of(steps)),
                primaryCtrl.loggedInUser
        );


        try {
            Recipe saved = server.addRecipe(recipe);

            System.out.println("Saved recipe ID = " + saved.id);
            for (var ri : primaryCtrl.currentRecipeToAdd.ingredients) {
                server.addIngredientToRecipe(
                        saved.id,
                        ri.ingredient.id,
                        1, //(int) ri.amount
                        Unit.PCS
                        //TODO: Since the functionality of adding amount is not yet
                        // implemented, saving temporary defaults is safer.
                );
            }
            System.out.println("Saving recipe...");
            System.out.println("Draft ingredient count = "
                    + primaryCtrl.currentRecipeToAdd.ingredients.size());
            primaryCtrl.currentRecipeToAdd.ingredients.clear();
            nameField.clear();
            stepsField.clear();
            //Once the recipe has been successfully saved to the server, this
            //draft is no longer valid and should be reset.

            System.out.println("Recipe saved!");

            primaryCtrl.showMainMenu();
            primaryCtrl.mainSceneCtrl.bigRefresh();
        } catch (Exception e) {
            System.out.println("Error saving recipe: " + e.getMessage());
        }
    }

    public void removeIngredient(){
        System.out.println("remove ingredient");
        Recipe_Ingredient selected = ingredientsList.getSelectionModel().getSelectedItem();
        if (selected == null) System.out.println("Selected recipe is null!");
        primaryCtrl.currentRecipeToAdd.ingredients.remove(selected);
        refreshIngredientsList();
        System.out.println("Removed ingredient!");
    }

    /**
     * opens recipe FXML for the purpose of adding one.
     */
    @FXML
    public void initialize() {
        ingredientsList.getItems().setAll(primaryCtrl.currentRecipeToAdd.ingredients.stream()
                .toList());
    }

    public void refreshIngredientsList() {
        ingredientsList.getItems().setAll(primaryCtrl.currentRecipeToAdd.ingredients.stream()
                .toList());
    }

}
