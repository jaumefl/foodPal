package server.database;

import commons.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {
    Recipe findByName(String name);
    List<Recipe> findByLanguageInIgnoreCase(List<String> languages);
}
