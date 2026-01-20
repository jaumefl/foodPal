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
        Ingredient ingr = new Ingredient(protein, carbs ,fat, null ,null);
        assertEquals(expected, ingr.getCalories());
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

    @Test
    void testRecipeSortingByName() {
        Recipe a = new Recipe("Apple Pie", null, null, null);
        Recipe b = new Recipe("Banana Bread", null, null, null);

        assertTrue(a.compareTo(b) < 0);
    }

    @Test
    void testCalorieComparator() {
        Recipe lowCal = new Recipe("Salad", null, null, null);
        Recipe highCal = new Recipe("Burger", null, null, null);

        Ingredient oil = new Ingredient(0, 0, 100, "Oil", "Fat");
        highCal.ingredients.add(new Recipe_Ingredient(highCal, oil, 1.0, null));

        List<Recipe> recipes = new java.util.ArrayList<>(List.of(highCal, lowCal));
        recipes.sort(Recipe.BY_CALORIES_INC);

        assertEquals("Salad", recipes.get(0).name);
    }

    @Test
    void testRecipeTotalNutritionalValues() {
        Ingredient beef = new Ingredient(26, 0, 15, "Beef", "Meat");
        Ingredient butter = new Ingredient(1, 0, 81, "Butter", "Fat");

        Recipe steak = new Recipe("Steak", null, null, null);
        steak.ingredients.add(new Recipe_Ingredient(steak, beef, 200.0, null));
        steak.ingredients.add(new Recipe_Ingredient(steak, butter, 20.0, null));

        assertEquals(27, steak.totalProtein());
        assertEquals(96, steak.totalFat());
        int expectedKcal = beef.calories + butter.calories;
        assertEquals(expectedKcal, steak.getCalories());
    }
}
