import commons.Ingredient;
import commons.LoginData;
import commons.Recipe;
import commons.Recipe_Ingredient;
import commons.dto.IngredientDTO;
import commons.dto.RecipeDTO;
import commons.dto.RecipeIngredientDTO;
import commons.dto.mappers.RecipeMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RecipeMapperTest {

    @Test
    void recipeDtoMapsBackToEntity_mapsBasicFields() {
        RecipeDTO dto = new RecipeDTO();
        dto.name = "Soup";
        dto.steps = List.of("Boil water");

        LoginData loginData = new LoginData();

        Recipe recipe = RecipeMapper.fromDTO(dto, loginData);

        assertEquals("Soup", recipe.name);
        assertEquals(List.of("Boil water"), recipe.steps);
    }

    @Test
    void recipeWithIngredientsMapsCorrectly() {
        Ingredient ingredient = new Ingredient();
        ingredient.id = 2;
        ingredient.name = "Carrot";

        Recipe_Ingredient ri = new Recipe_Ingredient();
        ri.ingredient = ingredient;

        Recipe recipe = new Recipe();
        recipe.name = "Stew";
        recipe.ingredients = List.of(ri);

        RecipeDTO dto = RecipeMapper.toDTO(recipe);

        assertEquals("Stew", dto.name);
        assertEquals(1, dto.ingredients.size());
        assertEquals("Carrot", dto.ingredients.get(0).name);
    }

}
