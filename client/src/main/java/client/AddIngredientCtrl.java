package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Ingredient;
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
    private TextField fiberField;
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
    private Label fiberError;
    @FXML
    private Label calorieError;


    @Inject
    public AddIngredientCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.server = server;
        this.primaryCtrl = primaryCtrl;

    }


    /**
     * Adds ingredient if all criteria are met.
     */
    @FXML
    public void addIngredient(){ // Can implement this method later to add a ingredient without going through the recipe scene
        boolean isVegan = veganCheck.isSelected();
        boolean isVegetarian = vegetarianCheck.isSelected();
        boolean hasAllergen = allergenCheck.isSelected();

        String name = nameField.getText();

        Integer protein = toInteger(proteinField, "Protein", proteinError); // Integer as what if 0? could have done -1 to be fair...
        if(protein==null){
            return;
        }

        Integer fiber = toInteger(fiberField, "Fiber", fiberError);
        if(fiber==null){
            return;
        }

        Integer fat = toInteger(fatField, "Fat", fatError);
        if(fat==null){
            return;
        }

        String caloriesText = calorieField.getText();
        int calorie;
        if(caloriesText.isBlank()) {
            calorie=0; // later will substitute an equation as mentioned in backlog
        }
        else {
            try {
                calorie = Integer.parseInt(caloriesText);
            } catch (NumberFormatException e) {
                calorieError.setText("Calories must be a number!");
                return;
            }
        }
        String locations = locationField.getText();
        String description = descriptionField.getText();
        Ingredient ingredient=new Ingredient(hasAllergen,fat,fiber,name,protein,isVegan,isVegetarian,calorie,description,locations); // due to null checks no int will be null.
        try {
            server.addIngredient(ingredient);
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
        if(num<0 || num>100){
            errorLabel.setText(fieldName + " must be between 0 and 100");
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

}
