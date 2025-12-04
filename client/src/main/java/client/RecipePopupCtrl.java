package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Ingredient;
import commons.Recipe;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;

import java.util.ArrayList;

public class RecipePopupCtrl {
    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    public Recipe recipe=new Recipe("", new ArrayList<>(),new ArrayList<>(),new ArrayList<>(), null);

    @FXML
    private Label name;

    @FXML
    private ListView<Ingredient> ingredientsList;  // do you guys want it as a list?

    @FXML
    private Label steps;

    @Inject
    public RecipePopupCtrl(PrimaryCtrl primaryCtrl,ServerUtils server) {
        this.server=server;
        this.primaryCtrl = primaryCtrl;
    }
    @FXML
    public void seeNutrionalValues(){
        return;
    }
    @FXML
    public void download(){
        return;
    }

    /**
     * Goes back to main menu.
     */
    @FXML
    public void goBack(){
        this.recipe=new Recipe("", new ArrayList<>(),new ArrayList<>(),new ArrayList<>(), null); // when ya leave you reset the recipe.
        primaryCtrl.showMainMenu();
    }

    public void setRecipe(Recipe recipe) {
        this.recipe = recipe;

        name.setText("Name: " + recipe.name);

        String builder = ""; // this doesn't work as intended
        int idx = 1;
        for (String step : recipe.steps) {
            builder += idx + ". " + step + "\n";
            idx++;
        }
        steps.setText("Steps:\n" + builder);

        ingredientsList.getItems().setAll(recipe.ingredients);

    }


    @FXML
    public void Edit() {
        primaryCtrl.openEditPopup(recipe);

    }


    @FXML
    public void initialize() {

        // Cell factory: each ingredient gets a row with a label + button
        ingredientsList.setCellFactory(listView -> new ListCell<>() {

            private final Label label = new Label();
            private final javafx.scene.control.Button button =
                    new javafx.scene.control.Button("Add to Shopping List");

            {
                // Button click handler
                button.setOnAction(e -> {
                    Ingredient ing = getItem();
                    if (ing != null) {
                        primaryCtrl.addIngredientToShoppingList(ing.name);
                        System.out.println("Added ingredient to shopping list: " + ing.name);
                    }
                });
            }

            @Override
            protected void updateItem(Ingredient ingredient, boolean empty) {
                super.updateItem(ingredient, empty);

                if (empty || ingredient == null) {
                    setGraphic(null);
                } else {
                    label.setText(ingredient.name);

                    // HBox layout: [Ingredient name]   [button]
                    var row = new javafx.scene.layout.HBox(10, label, button);
                    row.setStyle("-fx-padding: 5;");

                    setGraphic(row);
                }
            }
        });
    }


    // need in fxml file
    @FXML
    public void addExampleIngredientToShoppingList() {
        // You can change the string to pass real ingredient data later
        primaryCtrl.addIngredientToShoppingList("Example ingredient");
        System.out.println("Added item to shopping list from popup");
    }


}