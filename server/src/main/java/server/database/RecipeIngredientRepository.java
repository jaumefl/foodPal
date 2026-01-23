package server.database;

import commons.Recipe_Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RecipeIngredientRepository extends JpaRepository<Recipe_Ingredient, Long> {

    void deleteByRecipe_Id(long recipeId);
    void deleteByIngredient_Id(long ingredientId);
    Optional<Recipe_Ingredient> findByRecipe_IdAndIngredient_Id(long recipeId, long ingredientId);

    boolean existsByIngredient_Id(long ingredientId);
    @Query("select count(distinct ri.recipe.id) " +
            "from Recipe_Ingredient ri " +
            "where ri.ingredient.id = :ingredientId")
    long countRecipesUsingIngredient(@Param("ingredientId") long ingredientId);
}