package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.dto.IngredientDTO;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class AddIngredientCtrl {
    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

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
    private TextField locationField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private CheckBox veganCheck;

    @FXML
    private CheckBox vegetarianCheck;

    @FXML
    private CheckBox allergenCheck;

    @FXML
    private Label proteinError;
    @FXML
    private Label fatError;
    @FXML
    private Label carbsError;
    @FXML
    private Label calorieError;
    @FXML
    private Label carbohydrateError;


    @Inject
    public AddIngredientCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.server = server;
        this.primaryCtrl = primaryCtrl;

    }


    /**
     * Adds ingredient if all criteria are met.
     * // Can implement this method later to add an ingredient without going through the recipe scene
     */
    @FXML
    public void addIngredient(){

        //Get Diet Type.
        boolean isVegan = veganCheck.isSelected();
        boolean isVegetarian = vegetarianCheck.isSelected();
        boolean hasAllergen = allergenCheck.isSelected();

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
        String locations = locationField.getText();
        String description = descriptionField.getText();

        IngredientDTO dto = new IngredientDTO();
        dto.name = name;
        dto.protein = protein;
        dto.carbs = carbs;
        dto.fat = fat;
        dto.calories = calories;
        dto.allergen = hasAllergen;
        dto.vegan = isVegan;
        dto.vegetarian = isVegetarian;
        dto.description = description;
        dto.locations = locations;


        try {
            server.addIngredient(dto);
            System.out.println("Ingredient saved!");
            primaryCtrl.ingredientManagerCtrl.refreshIngredients();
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

    /**
     * Goes back to add ingredient.
     */
    @FXML public void goBack(){
        System.out.println("Going back");
        primaryCtrl.showIngredientManager();
    }

    private static int calculateCalories(int protein, int carbs, int fat) {
        return protein * 4 + carbs * 4 + fat * 9;
    }

}
