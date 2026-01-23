package server;

import commons.Ingredient;
import commons.Recipe;
import commons.Recipe_Ingredient;
import commons.Unit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import server.database.IngredientRepository;
import server.database.RecipeIngredientRepository;
import server.database.RecipeRepository;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class RecipeIngredientRepositoryTest {

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private RecipeIngredientRepository recipeIngredientRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void canPersistRecipeIngredientAndNavigateFromIngredient(){
        Ingredient ingredient = new Ingredient();
        ingredient.name = "Salt";
        ingredient = ingredientRepository.save(ingredient);

        Recipe recipe = new Recipe();
        recipe.name = "Soup";
        recipe = recipeRepository.save(recipe);

        Recipe_Ingredient ri = new Recipe_Ingredient();
        ri.recipe = recipe;
        ri.ingredient = ingredient;
        ri.amount = 1;
        //ri.unit = Unit.PCS;

        recipeIngredientRepository.save(ri);

        // need to reload from database to verify persistance
        entityManager.flush();
        entityManager.clear();
        // this forces a DB sync and reload

        // reload ingredient from DB
        Ingredient reloadedIng = ingredientRepository.findById(ingredient.id).orElseThrow();

        assertEquals(1, reloadedIng.recipes.size());
        assertEquals("Soup", reloadedIng.recipes.get(0).recipe.name);
    }
}