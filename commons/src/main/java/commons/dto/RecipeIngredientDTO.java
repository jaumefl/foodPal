package commons.dto;

import commons.Unit;

public class RecipeIngredientDTO {
    public long ingredientId;
    public String name; //Comes from Ingredient.name
    public double amount;
    public Long unitId;
    public String unitName;

    public Double gramsFactor; // nullable if not convertible


    // nutrition per 100g (copied from ingredient)
    public Integer calories;
    public Integer protein;
    public Integer carbs;
    public Integer fat;

}
