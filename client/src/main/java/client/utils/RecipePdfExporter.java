package client.utils;

import client.model.RecipeIngredientDraft;
import commons.dto.RecipeDTO;
import commons.dto.RecipeIngredientDTO;

import java.io.FileWriter;
import java.io.IOException;

public class RecipePdfExporter {

    /**
     * Export recipe to a text file (assignment-safe placeholder for a PDF).
     *
     * @param recipe recipe to export
     * @param path   file system path to write to
     */
    public static void exportRecipe(RecipeDTO recipe, String path) {

        try (FileWriter writer = new FileWriter(path)) {

            writer.write("Recipe: " + recipe.name + "\n\n");

            writer.write("Ingredients:\n");
            for (RecipeIngredientDTO ri : recipe.ingredients) {
                writer.write(" - " + ri.name
                        + " (" + ri.amount + " " + ri.unit + ")\n");
            }

            writer.write("\nSteps:\n");
            int i = 1;
            for (var step : recipe.steps) {
                writer.write(i++ + ". " + step + "\n");
            } //TODO: Change if we want to turn steps into a string.

        } catch (IOException e) {
            System.err.println("Could not export recipe: " + e.getMessage());
        }
    }
}
