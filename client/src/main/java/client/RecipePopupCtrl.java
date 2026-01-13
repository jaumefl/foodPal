package client;

import client.utils.ServerUtils;
import client.utils.RecipePdfExporter;
import com.google.inject.Inject;
import commons.dto.RecipeDTO;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.FileChooser;

import java.io.File;

public class RecipePopupCtrl {

    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    private RecipeDTO recipe;   // store selected recipe

    @Inject
    public RecipePopupCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.server = server;
        this.primaryCtrl = primaryCtrl;
    }

    /**
     * Sets the recipe currently displayed in this popup.
     *
     * @param recipe the recipe to display
     */
    public void setRecipe(RecipeDTO recipe) {
        this.recipe = recipe;
    }


    // SHOPPING LIST FEATURE
    @FXML
    public void addExampleIngredientToShoppingList() {
        primaryCtrl.addIngredientToShoppingList("Example ingredient");
        System.out.println("Added item to shopping list from popup");
    }

    // PDF EXPORT FEATURE
    @FXML
    public void downloadPdf() {
        try {
            if (recipe == null) {
                System.out.println("ERROR: No recipe set in popup.");
                return;
            }

            FileChooser chooser = new FileChooser();
            chooser.setTitle("Save Recipe as PDF");
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("PDF Files", "*.pdf")
            );

            File saveLocation = chooser.showSaveDialog(null);
            if (saveLocation == null) return; // user cancelled

            RecipePdfExporter.exportRecipe(recipe, saveLocation.getAbsolutePath());
            System.out.println("PDF exported successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
