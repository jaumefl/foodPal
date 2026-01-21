package server;

import commons.Ingredient;
import commons.Recipe;
import commons.Recipe_Ingredient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import server.database.RecipeRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class RecipeRepositoryTest {

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private TestEntityManager entityManager;
    //Ensures it tests DB behavior and not cache

    @Test
    void saveAndFindRecipe() {
        Recipe recipe = new Recipe();
        recipe.name = "Pancakes";

        Recipe saved = recipeRepository.save(recipe);

        entityManager.flush();
        entityManager.clear();

        Optional<Recipe> found =
                recipeRepository.findById(saved.id);

        assertTrue(found.isPresent());
        assertEquals("Pancakes", found.get().name);
    }

    @Test
    void recipePersistsIngredientLinks() {
        Ingredient ingredient = new Ingredient();
        ingredient.name = "Tomato";
        entityManager.persist(ingredient);

        Recipe recipe = new Recipe();
        recipe.name = "Salad";

        Recipe_Ingredient ri = new Recipe_Ingredient();
        ri.ingredient = ingredient;
        ri.recipe = recipe;

        recipe.ingredients = List.of(ri);

        recipeRepository.save(recipe);
        entityManager.flush();
        entityManager.clear();

        Recipe found = recipeRepository.findAll().get(0);
        assertEquals(1, found.getIngredients().size());
        assertEquals("Tomato",
                found.ingredients.get(0).ingredient.name);
    }

}
