package commons.dto.mappers;

import commons.Recipe;
import commons.LoginData;
import commons.dto.RecipeDTO;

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

        dto.cookingTools = recipe.cookingTools;
        dto.steps = recipe.steps;

        // Convert ingredients to DTOs FIX!!!
//        dto.ingredients = recipe.ingredients.stream()
//                .map(IngredientMapper::toDTO)
//                .collect(Collectors.toList());

        dto.createdById = (recipe.createdBy == null ? null : recipe.createdBy.id);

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
                dto.cookingTools,
                dto.ingredients.stream()
                        .map(IngredientMapper::fromDTO)
                        .collect(Collectors.toList()),
                dto.steps,
                creator   // inject LoginData separately, just in case it is deleted later
        );

        recipe.id = dto.id;

        return recipe;
    }
}
