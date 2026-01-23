package commons.dto.mappers;

import commons.Recipe;
import commons.LoginData;
import commons.dto.RecipeDTO;
import commons.Recipe_Ingredient;
import commons.dto.RecipeIngredientDTO;

import java.util.stream.Collectors;

//This class should convert between Recipe and RecipeDTO
public class RecipeMapper {

    /**
     * Converts a Recipe instance to a RecipeDTO.
     * @param recipe The recipe instance that is converted
     * @return The RecipeDTO instance
     */
    public static RecipeDTO toDTO(Recipe recipe) {
        if (recipe == null) return null;

        RecipeDTO dto = new RecipeDTO();
        dto.id = recipe.id;
        dto.name = recipe.name;
        dto.language = recipe.language;
        dto.steps = recipe.steps;



        dto.ingredients = recipe.ingredients.stream()
                .map(RecipeMapper::toIngredientDTO)
                .collect(Collectors.toList());

        dto.calories = recipe.getCalories();
        dto.createdBy = (recipe.createdBy == null ? null : recipe.createdBy);

        return dto;
    }

    /**
     * Converts an IngredientDTO instance to an Ingredient.
     * @param dto The RecipeDTO that is converted to Recipe
     * @param creator The LoginData of the user that created the recipe
     * @return The Recipe instance
     */
    public static Recipe fromDTO(RecipeDTO dto, LoginData creator) {
        if (dto == null) return null;

        Recipe recipe = new Recipe(
                dto.name,
                dto.steps,
                creator   // inject LoginData separately, just in case it is deleted later
        );
        recipe.language = dto.language;
        recipe.id = dto.id;

        return recipe;
    }

    private static RecipeIngredientDTO toIngredientDTO(Recipe_Ingredient ri) {
        RecipeIngredientDTO dto = new RecipeIngredientDTO();
        dto.ingredientId = ri.ingredient.id;
        dto.name = ri.ingredient.name;
        dto.amount = ri.amount;

        if (ri.unit != null) {
            dto.unitId = ri.unit.id;
            dto.unitName = ri.unit.name;
            dto.gramsFactor = ri.unit.gramsFactor;
        }


        dto.calories = ri.ingredient.getCalories();
        dto.protein = ri.ingredient.protein;
        dto.carbs = ri.ingredient.carbs;
        dto.fat = ri.ingredient.fat;

        return dto;
    }
}
