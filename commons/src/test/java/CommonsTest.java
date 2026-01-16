import static org.junit.jupiter.api.Assertions.*;

import commons.Config;
import commons.Ingredient;
import commons.Recipe;
import commons.Recipe_Ingredient;
import org.junit.jupiter.api.Test;
import java.util.List;

class CommonsTest {

    @Test
    void testIngredientCalorieCalculation() {
        Integer protein = 10, carbs = 20, fat = 5;
        Integer expected = (10 * 4) + (20 * 4) + (5 * 9);
        assertEquals(expected, Ingredient.calculateCalories(protein, carbs, fat));
    }

    @Test
    void testRecipeNutritionalAggregation() {
        Ingredient apple = new Ingredient(0, 14, 0, "Apple", "Fruit");
        Recipe recipe = new Recipe("Apple Snack", null, null, null);
        recipe.ingredients.add(new Recipe_Ingredient(recipe, apple, 100.0, null));

        assertEquals(14, recipe.totalCarbs());
        assertEquals(56, recipe.getCalories());
    }

    @Test
    void testConfigState() {
        Config config = new Config("http://localhost", "nl", List.of(1L, 2L));
        assertEquals("nl", config.language);
        assertTrue(config.favoriteRecipeIds.contains(1L));
    }
}
