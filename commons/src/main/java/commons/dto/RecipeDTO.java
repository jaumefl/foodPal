package commons.dto;

import commons.LoginData;

import java.util.List;

// Data Transfer Object for Ingredient
// Mirrors the Ingredient entity for a safe client-server transfer
public class RecipeDTO {
    public long id;

    public String name;

    public String language;

    //This should be changed into the actual object instead of strings
    public List<String> cookingTools;
    public List<RecipeIngredientDTO> ingredients;
    public List<String> steps;

    public int calories;

    // ID of the user who created the recipe (if login is used)
    public LoginData createdBy;

    /**
     * Empty constructor for JSON serialization.
     */
    public RecipeDTO() {
    }
}
