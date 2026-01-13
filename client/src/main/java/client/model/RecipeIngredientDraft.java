package client.model;

import commons.Unit;
//This client-side draft is meant to help DTO reads
public class RecipeIngredientDraft {
    public long ingredientId;
    public String ingredientName;
    public int amount;
    public Unit unit;

    @Override
    public String toString() {
        return ingredientName + " (" + amount + " "  + unit + ")";
    }
}
