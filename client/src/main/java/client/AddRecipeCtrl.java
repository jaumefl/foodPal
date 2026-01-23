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
import javafx.scene.control.cell.TextFieldListCell;
import javafx.util.converter.DefaultStringConverter;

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
        languageField.setItems(FXCollections.observableArrayList("English","Dutch","German", "Romanian"));
        refreshIngredientsList();
        ingredientsList.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                RecipeIngredientDraft selected =
                        ingredientsList.getSelectionModel().getSelectedItem();

                if (selected != null) {
                    primaryCtrl.editRecipeIngredient(selected);
                }
            }
        });
        stepsList.setEditable(true);

        stepsList.setCellFactory(lv -> {
            TextFieldListCell<String> cell =
                    new TextFieldListCell<>(new DefaultStringConverter()) {

                        @Override
                        public void commitEdit(String newValue) {
                            if (newValue == null) {
                                cancelEdit();
                                return;
                            }
                            String trimmed = newValue.trim();
                            if (trimmed.isEmpty()) {
                                cancelEdit();
                                return;
                            }
                            super.commitEdit(trimmed);
                        }
                    };

            cell.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !cell.isEmpty()) {
                    stepsList.edit(cell.getIndex());
                }
            });

            return cell;
        });

    }

    public void setCreateMode() {
        editMode = false;
        cloneMode = false;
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

        cloneMode = false;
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

                d.unitId = ri.unitId;
                d.unitName = ri.unitName;

                primaryCtrl.currentIngredientsToAdd.add(d);
            }
        }

        refreshIngredientsList();
    }

    public void setCloneMode(RecipeDTO recipe) {
        cloneMode = true;
        editMode = false;
        editingId = null;
        originalIngredientIds.clear();

        nameField.setText(recipe.name != null ? recipe.name + " - cloned" : "");

        stepsList.getItems().clear();
        if (recipe.steps != null) {
            stepsList.getItems().addAll(recipe.steps);
        }

        primaryCtrl.currentIngredientsToAdd.clear();

        if (recipe.ingredients != null) {
            for (var ri : recipe.ingredients) {
                RecipeIngredientDraft d = new RecipeIngredientDraft();
                d.ingredientName = ri.name;
                d.ingredientId = ri.ingredientId;
                d.amount = (int) ri.amount;

                d.unitId = ri.unitId;
                d.unitName = ri.unitName;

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
        primaryCtrl.showIngredientManagerForAdd();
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
     * if im not in edit mode, i just add the recipes and then the ingredients
     * if i am in edit mode, things change:
     * i have to first call the server update recipe
     * then for all the ingredients that haven't already been added
     * That is, the ones that are not in that HashSet with original ID's above
     * I add them to the server.
     */
    @FXML
    public void Save() {
        String name = nameField.getText();
        String language = languageField.getValue();
        List<String> steps = stepsList.getItems();

        //Transalte alerts
        String noName = switch (primaryCtrl.getUILanguage()){
          case "de" -> "Rezept hat keine Name.";
          case "nl" -> "Recept heeft geen naam.";
          case "ro" -> "Reteta nu are nume.";
          default -> "Recipe has no name.";
        };

        if (name == null || name.isBlank()) {
            alert(noName);
            return;
        }

        String noLanguage = switch(primaryCtrl.getUILanguage()){
            case "de" -> "Rezept hat keine Sprache.";
            case "nl" -> "Recept heeft geen taal.";
            case "ro" -> "Reteta nu are limba.";
            default -> "Recipe has no language.";
        };

        if (language == null || language.isBlank()) {
            alert(noLanguage);
            return;
        }

        String noSteps = switch(primaryCtrl.getUILanguage()){
            case "nl" -> "Instructies zijn leeg.";
            case "de" -> "Anweisungen sind leer.";
            case "ro" -> "Pasi sunt goi.";
            default -> "Steps are blank.";
        };

        if (steps == null || steps.isEmpty()) {
            alert(noSteps);
            return;
        }

        String noIngredients = switch(primaryCtrl.getUILanguage()){
            case "nl" -> "Recept heeft geen ingrediënten";
            case "de" -> "Rezept hat kein Zutaten";
            case "ro" -> "Reteta nu are ingrediente";
            default -> "Recipe has no ingredients";
        };

        if (primaryCtrl.currentIngredientsToAdd.isEmpty()) {
            alert(noIngredients);
            return;
        }

        for (RecipeIngredientDraft d : primaryCtrl.currentIngredientsToAdd) {
            if (d.amount <= 0) {
                alert("Ingredient amount must be positive.");
                return;
            }
            if (d.unitId <= 0) {
                alert("Ingredient unit is missing.");
                return;
            }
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
                    server.addIngredientToRecipe(saved.id, d.ingredientId, d.amount, d.unitId);
                }
            } else {
                server.updateRecipe(editingId, req);
                for (Long ingredientId : originalIngredientIds) {
                    server.removeIngredientFromRecipe(editingId, ingredientId);
                }

                for (RecipeIngredientDraft d : primaryCtrl.currentIngredientsToAdd) {
                    if (!originalIngredientIds.contains(d.ingredientId)) {
                        server.addIngredientToRecipe(editingId, d.ingredientId, d.amount, d.unitId);
                        originalIngredientIds.add(d.ingredientId);
                    }
                }
            }

            reset();
            primaryCtrl.mainSceneCtrl.bigRefresh();
            primaryCtrl.showMainMenu();

        } catch (Exception e) {
            e.printStackTrace();
            String saveError = switch(primaryCtrl.getUILanguage()){
                case "nl" -> "Een fout is opgetreden tijdens het opslaan:\n";
                case "de" -> "Error mit Rezept speichern:\n";
                case "ro" -> "Eroare la salvarea retetei:\n";
                default -> "Error saving recipe:\n";
            };
            alert(saveError + e.getMessage());
        }
    }

    private void reset() {
        editMode = false;
        cloneMode = false;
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


}
