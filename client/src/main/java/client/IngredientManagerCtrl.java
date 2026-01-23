package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;

import client.model.RecipeIngredientDraft;
import commons.dto.IngredientDTO;
import commons.dto.UnitDTO;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.ListCell;
import javafx.util.StringConverter;

import java.util.List;

public class IngredientManagerCtrl {
    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    @FXML
    private ListView<IngredientDTO> ingredientList;

    @FXML
    private TextField amountField;

    @FXML
    private ChoiceBox<UnitDTO> unitChoice;

    @FXML
    private Label usedInRecipesLabel;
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
        this.server = server;
        this.primaryCtrl = primaryCtrl;
    }

    /**
     * Goes back
     */
    @FXML
    public void goBack() {
        System.out.println("Going to add recipe.");
        primaryCtrl.showAddRecipe();
    }

    /**
     * button to change ingredient
     */
    @FXML
    public void changeIngredient() {
        IngredientDTO selected = ingredientList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            notSelected.setText("Please select an ingredient first!");
            return;
        }

        primaryCtrl.showEditIngredient(selected);
    }


    /**
     * Button to add Ingredient
     */
    @FXML
    public void addIngredient() {
        System.out.println("adding ingredient");
        primaryCtrl.showAddIngredient();
    }

    @FXML
    public void addCustomUnit() {
        primaryCtrl.showAddUnit();
    }

    public void refreshUnits() {
        List<UnitDTO> units = server.getAllUnits();
        unitChoice.getItems().setAll(units);
    }

    @FXML
    public void deleteIngredient() {
        IngredientDTO selected = ingredientList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            notSelected.setText("Please select an ingredient first!");
            return;
        }

        long count = selected.recipeCount; // coming from server

        String language = primaryCtrl.getUILanguage();
        if (count > 1) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            switch (language) {
                case "en":
                    alert.setTitle("Delete ingredient");
                    alert.setHeaderText("This ingredient is used in " + count + " recipes.");
                    alert.setContentText("Delete it from all recipes and remove it permanently?");
                    break;

                case "nl":
                    alert.setTitle("Ingrediënt verwijderen");
                    alert.setHeaderText("Dit ingrediënt wordt gebruikt in " + count + " recepten.");
                    alert.setContentText("Uit alle recepten verwijderen en definitief wissen?");
                    break;

                case "de":
                    alert.setTitle("Zutat löschen");
                    alert.setHeaderText("Diese Zutat wird in " + count + " Rezepten verwendet.");
                    alert.setContentText("Aus allen Rezepten löschen und dauerhaft entfernen?");
                    break;

                case "ro":
                    alert.setTitle("Ștergere ingredient");
                    alert.setHeaderText("Acest ingredient este folosit în " + count + " rețete.");
                    alert.setContentText("Ștergi din toate rețetele și îl elimini definitiv?");
                    break;

                default:
                    alert.setTitle("Delete ingredient");
                    alert.setHeaderText("This ingredient is used in " + count + " recipes.");
                    alert.setContentText("Delete it from all recipes and remove it permanently?");
            }

            ButtonType yes;
            ButtonType no;

            switch (language) {
                case "en":
                    yes = new ButtonType("Yes", ButtonBar.ButtonData.YES);
                    no  = new ButtonType("No",  ButtonBar.ButtonData.NO);
                    break;

                case "nl":
                    yes = new ButtonType("Ja",  ButtonBar.ButtonData.YES);
                    no  = new ButtonType("Nee", ButtonBar.ButtonData.NO);
                    break;

                case "de":
                    yes = new ButtonType("Ja",    ButtonBar.ButtonData.YES);
                    no  = new ButtonType("Nein",  ButtonBar.ButtonData.NO);
                    break;

                case "ro":
                    yes = new ButtonType("Da", ButtonBar.ButtonData.YES);
                    no  = new ButtonType("Nu", ButtonBar.ButtonData.NO);
                    break;

                default:
                    yes = new ButtonType("Yes", ButtonBar.ButtonData.YES);
                    no  = new ButtonType("No",  ButtonBar.ButtonData.NO);
            }

            alert.getButtonTypes().setAll(yes, no);

            var result = alert.showAndWait();
            if (result.isEmpty() || result.get() != yes) return;

            server.deleteIngredientEverywhere(selected.id); // NEW call
        } else {
            // either 0 or 1 recipe -> delete normally (or still everywhere, doesn't matter)
            server.deleteIngredientEverywhere(selected.id);
        }

        refreshIngredients();
    }

    private void openEditSelectedIngredient() {
        IngredientDTO selected = ingredientList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            notSelected.setText("Please select an ingredient first!");
            return;
        }
        notSelected.setText("");
        primaryCtrl.showEditIngredient(selected);
    }


    /**
     * initializes list view with ingredients and when you click on the list view it changes the labels. Very nice.
     *
     */
    @FXML
    public void initialize() {
        System.out.println("ingredient manager initialized!");

        unitChoice.setConverter(new StringConverter<>() {
            @Override
            public String toString(UnitDTO u) {
                return (u == null || u.name == null) ? "" : u.name;
            }

            @Override
            public UnitDTO fromString(String s) {
                return unitChoice.getItems().stream()
                        .filter(u -> u != null && u.name != null && u.name.equalsIgnoreCase(s))
                        .findFirst()
                        .orElse(null);
            }
        });

        List<UnitDTO> units = server.getAllUnits();
        unitChoice.getItems().setAll(units);

        UnitDTO defaultUnit = units.stream()
                .filter(u -> u != null && u.name != null)
                .findFirst()
                .orElse(units.isEmpty() ? null : units.get(0));
        unitChoice.setValue(defaultUnit);

        refreshIngredients();

        //DTOs should stay as data, and not have a toString
        ingredientList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(IngredientDTO item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.name);
            }
        });

        ingredientList.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldVal, selected) -> {
                    if (selected == null) return;
                    showIngredientDetails(selected);
                });
        ingredientList.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                openEditSelectedIngredient();
            }
        });

    }



    @FXML
    public void editIngredient() {
        openEditSelectedIngredient();
    }

    /**
     * Refreshes list view and makes ingredient pairs.
     */
    public void refreshIngredients() {
        // remember current selection
        IngredientDTO selected = ingredientList.getSelectionModel().getSelectedItem();
        Long selectedId = (selected == null) ? null : selected.id;
        List<IngredientDTO> ingredients = server.getAllIngredients();
        ingredientList.getItems().setAll(ingredients);
        if (selectedId != null) {
            selectIngredientById(selectedId);
            IngredientDTO reselected = ingredientList.getSelectionModel().getSelectedItem();
            if (reselected != null) showIngredientDetails(reselected);
        }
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
            amount = Integer.parseInt(amountField.getText().replace(',', '.').trim());
            if (amount <= 0) {
                notSelected.setText("Amount must be greater than 0!");
                return;
            }
        } catch (Exception e) {
            notSelected.setText("Please enter a valid amount!");
            return;
        }

        UnitDTO unit = unitChoice.getValue();
        if (unit == null) {
            notSelected.setText("Please select a unit!");
            return;
        }

        boolean alreadyAdded = primaryCtrl.currentIngredientsToAdd.stream()
                .anyMatch(i -> i.ingredientId == selected.id);
        if (alreadyAdded) {
            notSelected.setText("Already added this ingredient!");
            return;
        }

        RecipeIngredientDraft draft = new RecipeIngredientDraft();
        draft.ingredientId = selected.id;
        draft.ingredientName = selected.name;
        draft.amount = amount;
        draft.unitId = unit.id;
        draft.unitName = unit.name;

        primaryCtrl.currentIngredientsToAdd.add(draft);
        primaryCtrl.addRecipeCtrl.refreshIngredientsList();

        notSelected.setText("");
        amountField.clear();

        openAddMode();
    }


    public void clearFields() {
        nameLabel.setText("");
        amountField.clear();
    }

    public void openAddMode() {
        ingredientList.setDisable(false);
        editingDraft = null;
        clearFields();
    }

    public void openEditMode(RecipeIngredientDraft draft) {
        ingredientList.setDisable(true);
        editingDraft = draft;
        selectIngredientById(draft.ingredientId);

        amountField.setText(String.valueOf(draft.amount));
        unitChoice.setValue(resolveUnitForDraft(draft));
    }

    public void updateIngredient() {
        int amount;
        try {
            amount = Integer.parseInt(amountField.getText().replace(',', '.').trim());
        } catch (Exception e) {
            notSelected.setText("Please enter a valid amount!");
            return;
        }

        UnitDTO unit = unitChoice.getValue();
        if (unit == null) {
            notSelected.setText("Please select a unit!");
            return;
        }

        editingDraft.amount = amount;
        editingDraft.unitId = unit.id;
        editingDraft.unitName = unit.name;

        primaryCtrl.addRecipeCtrl.refreshIngredientsList();
        openAddMode();
    }

    @FXML
    public void addIngredientToRecipe() {
        if (editingDraft == null) {
            addToRecipe();
        } else {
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

    private UnitDTO resolveUnitForDraft(RecipeIngredientDraft draft) {
        if (draft == null) return null;

        for (UnitDTO u : unitChoice.getItems()) {
            if (u != null && u.id == draft.unitId) return u;
        }

        if (draft.unitName != null) {
            for (UnitDTO u : unitChoice.getItems()) {
                if (u != null && u.name != null && u.name.equalsIgnoreCase(draft.unitName)) {
                    return u;
                }
            }
        }

        return unitChoice.getItems().isEmpty() ? null : unitChoice.getItems().get(0);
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
        usedInRecipesLabel.setText("Used in recipes: " + ingredient.recipeCount);
    }
}
