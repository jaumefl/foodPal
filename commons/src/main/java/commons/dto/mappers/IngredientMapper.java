package commons.dto.mappers;

import commons.Ingredient;
import commons.dto.IngredientDTO;

//This class should convert between Ingredient and IngredientDTO
public class IngredientMapper {

    /**
     * Converts an Ingredient instance to a DTO.
     * @param ingredient The ingredient that is converted to IngredientDTO
     * @return The IngredientDTO instance
     */
    public static IngredientDTO toDTO(Ingredient ingredient) {
        if (ingredient == null) return null;

        IngredientDTO dto = new IngredientDTO();
        dto.id = ingredient.id;
        dto.name = ingredient.name;
        dto.protein = ingredient.protein;
        dto.fat = ingredient.fat;
        dto.carbs = ingredient.carbs;
        dto.calories = ingredient.calories;

        dto.allergen = ingredient.allergen;
        dto.vegetarian = ingredient.vegetarian;
        dto.vegan = ingredient.vegan;

        dto.description = ingredient.description;
        dto.locations = ingredient.locations;

        return dto;
    }

    /**
     * Converts an IngredientDTO instance to an Ingredient.
     * @param dto The ingredientDTO that is converted to Ingredient
     * @return The Ingredient instance
     */
    public static Ingredient fromDTO(IngredientDTO dto) {
        if (dto == null) return null;

        Ingredient ingredient = new Ingredient(
                dto.protein,
                dto.carbs,
                dto.fat,
                dto.allergen,
                dto.vegan,
                dto.vegetarian,
                dto.name,
                dto.description,
                dto.locations
        );

        ingredient.id = dto.id;
        ingredient.calories = dto.calories; // optional, but safe

        return ingredient;
    }
}