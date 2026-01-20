package commons.dto;

import commons.Unit;
// This DTO defines the structure of what server expects
public class AddIngredientToRecipeRequest {

    public long ingredientId;
    public int amount;
    public long unitId;

    // Constructor required for JSON deserialization
    public AddIngredientToRecipeRequest() {}
}