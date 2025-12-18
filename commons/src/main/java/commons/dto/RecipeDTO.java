package commons.dto;

import java.util.List;

// Data Transfer Object for Ingredient
// Mirrors the Ingredient entity for a safe client-server transfer
public class RecipeDTO {
    public long id;

    public String name;

    //This should be changed into the actual object instead of strings
    public List<String> cookingTools;
    public List<IngredientDTO> ingredients;
    public List<String> steps;

    // ID of the user who created the recipe (if login is used)
    public Long createdById;

    /**
     * Empty constructor for JSON serialization.
     */
    public RecipeDTO() {
    }
}
