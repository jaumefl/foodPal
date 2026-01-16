package commons.dto;
import commons.Unit;

public class ShoppingListItemDTO {
    public long id;
    public long ingredientId;
    public String ingredientName;
    public double amount;
    public Unit unit;
    public long userId;
    public Long recipeId; // nullable
}
