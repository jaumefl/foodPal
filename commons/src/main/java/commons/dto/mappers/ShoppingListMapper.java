package commons.dto.mappers;

import commons.ShoppingListItem;
import commons.dto.ShoppingListItemDTO;

public class ShoppingListMapper {
    private ShoppingListItemDTO toDto(ShoppingListItem item) {
        ShoppingListItemDTO dto = new ShoppingListItemDTO();
        dto.id = item.id;
        dto.ingredientId = item.ingredient.id;
        dto.ingredientName = item.ingredient.name;
        dto.amount = item.amount;
        dto.unit = item.unit;
        if (item.recipe != null) {
            dto.recipeId = item.recipe.id;
        }
        return dto;
    }

}
