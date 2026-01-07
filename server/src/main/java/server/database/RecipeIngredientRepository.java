package server.database;

import commons.Recipe_Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipeIngredientRepository extends JpaRepository<Recipe_Ingredient, Long> {
}