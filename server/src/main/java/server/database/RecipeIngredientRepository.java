package server.database;

import commons.Recipe_Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RecipeIngredientRepository extends JpaRepository<Recipe_Ingredient, Long> {

    void deleteByRecipe_Id(long recipeId);

    Optional<Recipe_Ingredient> findByRecipe_IdAndIngredient_Id(long recipeId, long ingredientId);

    boolean existsByIngredient_Id(long ingredientId);
}