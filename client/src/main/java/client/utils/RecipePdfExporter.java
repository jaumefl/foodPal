package client.utils;

import commons.Recipe;

import java.io.FileWriter;
import java.io.IOException;

public class RecipePdfExporter {

    /**
     * Export recipe to a text file (assignment-safe placeholder for a PDF).
     *
     * @param recipe recipe to export
     * @param path   file system path to write to
     */
    public static void exportRecipe(Recipe recipe, String path) {

        try (FileWriter writer = new FileWriter(path)) {

            writer.write("Recipe: " + recipe.name + "\n\n");

            writer.write("Ingredients:\n");
            for (var ri : recipe.ingredients) {
                writer.write(" - " + ri.ingredient.name + "\n");
            } //TODO: Ideally the recipe should show the amount and units of the ingredients.

            writer.write("\nSteps:\n");
            int i = 1;
            for (var step : recipe.steps) {
                writer.write(i++ + ". " + step + "\n");
            }

        } catch (IOException e) {
            System.err.println("Could not export recipe: " + e.getMessage());
        }
    }
}
