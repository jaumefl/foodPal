package client;

import client.model.RecipeIngredientDraft;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.dto.CreateRecipeRequest;
import commons.dto.RecipeDTO;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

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
    private ListView<RecipeIngredientDraft> ingredientsList;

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

        if (steps == null || steps.isBlank()) {
            System.out.println("Step field is blank!");
            return;
        }


        if (name == null ||name.isBlank()) {
            System.out.println("Recipe has no name.");
            return;
        }

        if (primaryCtrl.currentIngredientsToAdd.isEmpty()) {
            System.out.println("Recipe has no ingredients.");
            return;
        }


        CreateRecipeRequest request = new CreateRecipeRequest();
        request.name = nameField.getText();
        request.steps = List.of(stepsField.getText());
        request.loginData = primaryCtrl.loggedInUser;



        try {
            RecipeDTO savedRecipe = server.addRecipe(request);

            for (RecipeIngredientDraft draft : primaryCtrl.currentIngredientsToAdd) {
                server.addIngredientToRecipe(
                        savedRecipe.id,
                        draft.ingredientId,
                        draft.amount,
                        draft.unit

                );
            }

            primaryCtrl.currentIngredientsToAdd.clear();
            nameField.clear();
            stepsField.clear();
            ingredientsList.getItems().clear();
            //Once the recipe has been successfully saved to the server, this
            //draft is no longer valid and should be reset.


            primaryCtrl.showMainMenu();
            primaryCtrl.mainSceneCtrl.bigRefresh();

            System.out.println("Recipe saved!");

        } catch (Exception e) {
            System.out.println("Error saving recipe: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void removeIngredient(){
        System.out.println("remove ingredient");
        RecipeIngredientDraft selected = ingredientsList.getSelectionModel().getSelectedItem();
        if (selected == null) System.out.println("Selected ingredient is null!");
        primaryCtrl.currentIngredientsToAdd.remove(selected);
        refreshIngredientsList();
        System.out.println("Removed ingredient!");
        /**
         * TODO: I believe that after my change, this only deletes an ingredient from the draft
         * of a Recipe (so a not saved recipe). When editing recipes, this might need a
         * change.
         */

    }

    /**
     * opens recipe FXML for the purpose of adding one.
     */
    @FXML
    public void initialize() {
//        ingredientsList.getItems().setAll(primaryCtrl.currentRecipeToAdd.ingredients.stream()
//                .toList());
        refreshIngredientsList();
    }

    public void refreshIngredientsList() {
        ingredientsList.getItems().setAll(primaryCtrl.currentIngredientsToAdd);
//        ingredientsList.getItems().setAll(primaryCtrl.currentRecipeToAdd.ingredients.stream()
//                .toList());
    }

}
