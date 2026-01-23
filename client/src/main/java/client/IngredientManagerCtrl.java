package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;

import client.model.RecipeIngredientDraft;
import commons.dto.IngredientDTO;
import commons.Unit;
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
    @FXML private Label carbsLabel;
    @FXML private Label caloriesLabel;
    @FXML private Label notSelected;

    @FXML
    private Button deleteIngredientButton;

    private RecipeIngredientDraft editingDraft;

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

    @FXML
    public void deleteIngredient() {
        IngredientDTO selected = ingredientList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            notSelected.setText("Please select an ingredient first!");
            return;
        }

        server.deleteIngredient(selected.id);
        refreshIngredients();
    }



    /**
     * initializes list view with ingredients and when you click on the list view it changes the labels. Very nice.
     *
     */
    @FXML
    public void initialize() {
        System.out.println("ingredient manager initialized!");

        unitChoice.getItems().setAll(Unit.values());
        unitChoice.setValue(Unit.PCS);


        refreshIngredients();

        //DTOs should stay as data, and not have a toString
        ingredientList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(IngredientDTO item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ||item == null ? null : item.name);
            }
        });

        ingredientList.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldVal, selected) -> {
                    if (selected == null) return;

                    showIngredientDetails(selected);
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
     * If ingredient is selected lets you click on button and eventually will let you add it to recipe.
     * COULD MAKE DISAPPEARING BUTTON but I tried to but couldn't figure it out.
     * addToRecipeButton.setDisable(true);
     * ingredientList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
     *     addToRecipeButton.setDisable(newVal == null);
     * }); something like this in initialize.
     */

    public void addToRecipe() {
        IngredientDTO selected = ingredientList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            notSelected.setText("Please select an ingredient first!");
            return;
        }

        int amount;
        try {
            amount = Integer.parseInt(amountField.getText());
            if (amount <= 0) {
                notSelected.setText("Amount must be greater than 0!");
                return;
            }
        } catch (NumberFormatException e) {
            notSelected.setText("Please enter a valid amount!");
            return;
        }

        Unit unit = unitChoice.getValue();
        if (unit == null){
            notSelected.setText("Please select a unit!");
            return;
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

        notSelected.setText("");
        amountField.clear();

        System.out.println("Added ingredient "+selected.name);

        openAddMode();
    }

    public void clearFields() {
        nameLabel.setText("");
        amountField.clear();
    }

    public void openAddMode(){
        ingredientList.setDisable(false);
        editingDraft = null;
        clearFields();
    }

    public void openEditMode(RecipeIngredientDraft draft) {
        ingredientList.setDisable(true);
        editingDraft = draft;
        selectIngredientById(draft.ingredientId);

        amountField.setText(String.valueOf(draft.amount));
        unitChoice.setValue(draft.unit);

    }

    public void updateIngredient() {
        editingDraft.amount = Integer.parseInt(amountField.getText());
        editingDraft.unit = unitChoice.getValue();

        primaryCtrl.addRecipeCtrl.refreshIngredientsList();
        openAddMode();
    }

    @FXML
    public void addIngredientToRecipe(){
        if(editingDraft == null){
            addToRecipe();
        } else{
            updateIngredient();
        }
    }

    private void selectIngredientById(Long ingredientId) {
        if (ingredientId == null) return;

        for (IngredientDTO dto : ingredientList.getItems()) {
            if (ingredientId.equals(dto.id)) {
                ingredientList.getSelectionModel().select(dto);
                ingredientList.scrollTo(dto);
                break;
            }
        }
    }

    private void showIngredientDetails(IngredientDTO ingredient) {
        if (ingredient == null) return;

        System.out.println(ingredient.name);

        nameLabel.setText("Name: " + ingredient.name);
        carbsLabel.setText("Carbs per 100g: " + ingredient.carbs);
        proteinLabel.setText("Protein per 100g: " + ingredient.protein);
        fatLabel.setText("Fat per 100g: " + ingredient.fat);
        caloriesLabel.setText("Calories per 100g: " + ingredient.calories);
        descriptionLabel.setText("Description: " + ingredient.description);
    }

}
