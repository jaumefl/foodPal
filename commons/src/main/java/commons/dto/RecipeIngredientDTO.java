package commons.dto;

import commons.Unit;

public class RecipeIngredientDTO {
    public long ingredientId;
    public String name; //Comes from Ingredient.name
    public double amount;
    public Unit unit;

    // nutrition per 100g (copied from ingredient)
    public Integer calories;
    public Integer protein;
    public Integer carbs;
    public Integer fat;

}
