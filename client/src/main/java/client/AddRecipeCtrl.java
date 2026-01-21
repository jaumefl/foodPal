package client;

import client.model.RecipeIngredientDraft;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.dto.CreateRecipeRequest;
import commons.dto.RecipeDTO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class AddRecipeCtrl {

    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    // true = edit mode, false = create mode
    private boolean editMode = false;
    private boolean cloneMode = false;
    private Long editingId;
    private final Set<Long> originalIngredientIds = new HashSet<>();

    @FXML
    private TextField nameField;

    @FXML
    private ChoiceBox<String> languageField;

    // changed from TextArea to ListView<String>
    @FXML
    private ListView<String> stepsList;

    @FXML
    private ListView<RecipeIngredientDraft> ingredientsList;

    @Inject
    public AddRecipeCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.primaryCtrl = primaryCtrl;
        this.server = server;
    }

    @FXML
    public void initialize() {
        setLanguageFieldLanguages();
        refreshIngredientsList();
    }

    public void setCreateMode() {
        editMode = false;
        editingId = null;
        originalIngredientIds.clear();

        nameField.clear();
        languageField.setValue(null);
        stepsList.getItems().clear();

        primaryCtrl.currentIngredientsToAdd.clear();
        refreshIngredientsList();
    }

    public void setEditMode(RecipeDTO recipe) {
        if (recipe == null) return;

        editMode = true;
        editingId = recipe.id;

        nameField.setText(recipe.name != null ? recipe.name : "");
        languageField.setValue(recipe.language != null ? recipe.language : "");

        stepsList.getItems().clear();
        if (recipe.steps != null) {
            stepsList.getItems().addAll(recipe.steps);
        }

        primaryCtrl.currentIngredientsToAdd.clear();
        originalIngredientIds.clear();
        if (recipe.ingredients != null) {
            for (var ri : recipe.ingredients) {
                originalIngredientIds.add(ri.ingredientId);
                RecipeIngredientDraft d = new RecipeIngredientDraft();
                d.ingredientName = ri.name;
                d.ingredientId = ri.ingredientId;
                d.amount = (int) ri.amount;
                d.unit = ri.unit;
                primaryCtrl.currentIngredientsToAdd.add(d);
            }
        }

        refreshIngredientsList();
    }

    public void setCloneMode(RecipeDTO recipe) {
        cloneMode = true;
        editMode = false;
        editingId = null;

        nameField.setText(recipe.name != null ? recipe.name + " - cloned" : "");

        stepsList.getItems().clear();
        if (recipe.steps != null) {
            stepsList.getItems().addAll(recipe.steps);
        }

        primaryCtrl.currentIngredientsToAdd.clear();
        originalIngredientIds.clear();

        if (recipe.ingredients != null) {
            for (var ri : recipe.ingredients) {
                RecipeIngredientDraft d = new RecipeIngredientDraft();
                d.ingredientName = ri.name;
                d.ingredientId = ri.ingredientId;
                d.amount = (int) ri.amount;
                d.unit = ri.unit;
                primaryCtrl.currentIngredientsToAdd.add(d);
            }
        }

        refreshIngredientsList();
    }

    @FXML
    public void GoToMain() {
        primaryCtrl.showMainMenu();
    }

    @FXML
    public void addIngredient() {
        primaryCtrl.showIngredientManager();
    }

    /**
     * if it is in edit mode, then i want to also delete the existing ingredient
     * if it is in create mode , just delete it.
     */
    @FXML
    public void removeIngredient() {
        RecipeIngredientDraft selected = ingredientsList.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        if (editMode) {
            server.removeIngredientFromRecipe(editingId, selected.ingredientId);
            originalIngredientIds.remove(selected.ingredientId);
        }

        primaryCtrl.currentIngredientsToAdd.remove(selected);
        refreshIngredientsList();
    }

    @FXML
    public void addStep() {
        TextInputDialog dialog = new TextInputDialog();
        Optional<String> res = dialog.showAndWait();
        if (res.isEmpty()) return;

        String step = res.get().trim();
        if (step.isEmpty()) return;

        stepsList.getItems().add(step);
    }

    @FXML
    public void removeStep() {
        int i = stepsList.getSelectionModel().getSelectedIndex();
        if (i < 0) return;

        stepsList.getItems().remove(i);
    }

    @FXML
    public void moveStepUp() {
        int i = stepsList.getSelectionModel().getSelectedIndex();
        if (i <= 0) return;

        var items = stepsList.getItems();
        String cur = items.get(i);
        items.set(i, items.get(i - 1));
        items.set(i - 1, cur);

        stepsList.getSelectionModel().select(i - 1);
    }

    @FXML
    public void moveStepDown() {
        int i = stepsList.getSelectionModel().getSelectedIndex();
        if (i < 0) return;

        var items = stepsList.getItems();
        if (i >= items.size() - 1) return;

        String cur = items.get(i);
        items.set(i, items.get(i + 1));
        items.set(i + 1, cur);

        stepsList.getSelectionModel().select(i + 1);
    }

    /**
     * this has become rather complicated.
     * first of all i want to check so that nothing is null.
     * then i create a recipe request without the ingredients, grabbing stuff only from the fields
     * if im not in edit mode , i just add the recipes and then the ingredients
     * if i am in edit mode, things change:
     * i have to first call the server update recipe
     * then for all the ingredients that haven't already been added
     * That is, the ones that are not in that HashSet with original ID's above
     * I add them to the server.
     */
    @FXML
    public void Save() {
        String name = nameField.getText();
        String language = translateLanguagesToEnglish(languageField.getValue());
        List<String> steps = stepsList.getItems();

        if (name == null || name.isBlank()) {
            alert("Recipe has no name.");
            return;
        }

        if (language == null || language.isBlank()) {
            alert("Recipe has no language.");
            return;
        }

        if (steps == null || steps.isEmpty()) {
            alert("Steps are blank.");
            return;
        }

        if (primaryCtrl.currentIngredientsToAdd.isEmpty()) {
            alert("Recipe has no ingredients.");
            return;
        }

        CreateRecipeRequest req = new CreateRecipeRequest();
        req.name = name.trim();
        req.language = language.trim();
        req.steps = List.copyOf(steps);
        req.loginData = primaryCtrl.loggedInUser;

        try {
            if (!editMode) {
                RecipeDTO saved = server.addRecipe(req);
                for (RecipeIngredientDraft d : primaryCtrl.currentIngredientsToAdd) {
                    server.addIngredientToRecipe(saved.id, d.ingredientId, d.amount, d.unit);
                }
            } else {
                server.updateRecipe(editingId, req);
                for (RecipeIngredientDraft d : primaryCtrl.currentIngredientsToAdd) {
                    if (!originalIngredientIds.contains(d.ingredientId)) {
                        server.addIngredientToRecipe(editingId, d.ingredientId, d.amount, d.unit);
                        // so if user hits Save twice, it won't try to add again
                        originalIngredientIds.add(d.ingredientId);
                    }
                }
            }

            reset();
            primaryCtrl.mainSceneCtrl.bigRefresh();
            primaryCtrl.showMainMenu();

        } catch (Exception e) {
            e.printStackTrace();
            alert("Error saving recipe:\n" + e.getMessage());
        }
    }

    private void reset() {
        editMode = false;
        editingId = null;
        originalIngredientIds.clear();
        primaryCtrl.currentIngredientsToAdd.clear();

        nameField.clear();
        languageField.setValue(null);
        stepsList.getItems().clear();
        ingredientsList.getItems().clear();
    }

    private void alert(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();
    }

    public void refreshIngredientsList() {
        ingredientsList.getItems().setAll(primaryCtrl.currentIngredientsToAdd);
    }

    /**
     * Updates the language of the languages you can choose for a recipe
     * */
    public void setLanguageFieldLanguages(){
        switch (primaryCtrl.getUILanguage()){
            case "de":
                languageField.setItems(
                        FXCollections.observableArrayList("Englisch", "Niederlandisch", "Deutsch"));
                break;
            case "nl":
                languageField.setItems(
                        FXCollections.observableArrayList("Engels", "Nederlands", "Duits"));
                break;
            //case "en" is already the default case
            default:
                languageField.setItems(
                        FXCollections.observableArrayList("English", "Dutch", "German"));
        }
    }

    //220
    private String translateLanguagesToEnglish(String language){
        String result = "";
        switch(primaryCtrl.getUILanguage()){

            case "de":
                result = switch(language){
                    case "Niederlandisch" -> "Dutch";
                    case "Deutsch" -> "German";
                    default -> "English";
                };
                break;
            case "nl":
                result = switch (language){
                    case "Duits" -> "German";
                    case "Nederlands" -> "Dutch";
                    default -> "English";
                };
                break;
            default:
                //absolutely nothing since in the "english" state, all langCodes are correct
        }
        return result;
    }
}