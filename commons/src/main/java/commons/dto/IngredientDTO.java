package commons.dto;

// Data Transfer Object for Ingredient
// Mirrors the Ingredient entity for a safe client-server transfer
public class IngredientDTO {

    public long id;

    public String name;
    public Integer protein;
    public Integer fat;
    public Integer carbs;
    public Integer calories;

    public boolean allergen;
    public boolean vegetarian;
    public boolean vegan;

    public String description;
    public String locations;

    /**
     * Empty constructor for JSON serialization.
     */
    public IngredientDTO() {
    }
}