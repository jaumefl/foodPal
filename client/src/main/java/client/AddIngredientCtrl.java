package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.dto.IngredientDTO;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class AddIngredientCtrl {
    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;


    private boolean editMode = false;
    private Long editingId = null;

    @FXML
    private TextField nameField;
    @FXML
    private TextField calorieField;
    @FXML
    private TextField proteinField;
    @FXML
    private TextField fatField;
    @FXML
    private TextField carbsField;

    @FXML
    private TextArea descriptionField;


    boolean throughShopping=false;


    @FXML
    private Label proteinError;
    @FXML
    private Label fatError;
    @FXML
    private Label carbsError;
    @FXML
    private Label calorieError;


    @Inject
    public AddIngredientCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.server = server;
        this.primaryCtrl = primaryCtrl;

    }

    /**
     * Set controller in edit mode and prefill the fields.
     * @param ingredient - the ingredient to edit
     */
    public void setEditMode(IngredientDTO ingredient) {
        if (ingredient == null) return;

        editMode = true;
        editingId = ingredient.id;

        nameField.setText(ingredient.name != null ? ingredient.name : "");
        proteinField.setText(ingredient.protein != null ? String.valueOf(ingredient.protein) : "");
        carbsField.setText(ingredient.carbs != null ? String.valueOf(ingredient.carbs) : "");
        fatField.setText(ingredient.fat != null ? String.valueOf(ingredient.fat) : "");
        calorieField.setText(ingredient.calories != null ? String.valueOf(ingredient.calories) : "");
        descriptionField.setText(ingredient.description != null ? ingredient.description : "");

        proteinError.setText("");
        carbsError.setText("");
        fatError.setText("");
        calorieError.setText("");
    }

    /**
     * Resets to create mode
     */
    public void setCreateMode() {
        editMode = false;
        editingId = null;
    }

    /**
     * Adds ingredient if all criteria are met.
     * // Can implement this method later to add an ingredient without going through the recipe scene
     */
    @FXML
    public void addIngredient(){


        //Get nameType.
        String name = nameField.getText().trim();

        if(name.isEmpty()){
            System.out.println("Name is blank, retry.");
            return;
        }
        Integer protein = toInteger(proteinField, "Protein", proteinError);
        Integer carbs = toInteger(carbsField, "Carbohydrate" , carbsError);
        Integer fat = toInteger(fatField, "Fat", fatError);

        if(protein == null || carbs == null || fat == null){
            return;
        }
        String caloriesText = calorieField.getText();
        Integer calories = calculateCalories(protein, carbs, fat);
        if(caloriesText.isBlank()) {
            calories=0; // later will substitute an equation as mentioned in backlog
        }
        else {
            try {
                calories = Integer.parseInt(caloriesText);
            } catch (NumberFormatException e) {
                calorieError.setText("Calories must be a number!");
                return;
            }
        }
        String description = descriptionField.getText();

        IngredientDTO dto = new IngredientDTO();
        dto.name = name;
        dto.protein = protein;
        dto.carbs = carbs;
        dto.fat = fat;
        dto.calories = calories;
        dto.description = description;


        try {
            if (!editMode) {
                server.addIngredient(dto);
            } else {
                if (editingId == null) {
                    System.out.println("Editing id is missing!");
                    return;
                }
                dto.id = editingId;
                // IMPORTANT: you need a matching endpoint in ServerUtils, e.g. updateIngredient(dto) or updateIngredient(editingId, dto)
                server.updateIngredient(dto);
            }

            System.out.println("Ingredient saved!");


            if(throughShopping){
                primaryCtrl.addToShoppingAndPantryCtrl.refreshIngredients();
            }
            else {
                primaryCtrl.ingredientManagerCtrl.refreshIngredients();
                primaryCtrl.addRecipeCtrl.refreshIngredientsList();
            }
            setCreateMode();
            goBack();

        } catch (Exception e) {
            System.out.println("Error saving Ingredient: " + e.getMessage());
        }


    }

    /**
     * Takes an input and decide if it's a valid number. If it isn't it sets a label red.
     * @param field field to check
     * @param fieldName name of the field
     * @param errorLabel label to flag
     * @return a valid integer or null.
     */
    private Integer toInteger(TextField field, String fieldName, Label errorLabel) {
        String text = field.getText();
        Integer num;
        if (text.isBlank()) {
            errorLabel.setText(fieldName + " cannot be empty!");
            return null;
        }
        try {
            num=Integer.parseInt(text);
        } catch (NumberFormatException e) {
            errorLabel.setText(fieldName + " must be a number!");
            return null;
        }
        if(num < 0){
            errorLabel.setText(fieldName + " must be equal/or higher than zero!");
            return null;
        }
        return num;
    }

    public void setThroughShopping(boolean throughShopping) {
        this.throughShopping = throughShopping;
    }

    /**
     * Goes back to add ingredient.
     */
    @FXML public void goBack(){
        System.out.println("Going back");
        if(!throughShopping){
            primaryCtrl.showIngredientManager();
        }
        else{
            throughShopping=false;
            primaryCtrl.showAddShoppingAndPantry();
        }

    }

    private static int calculateCalories(int protein, int carbs, int fat) {
        return protein * 4 + carbs * 4 + fat * 9;
    }

}
