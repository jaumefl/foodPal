package server.database;

import commons.Recipie;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipeRepository extends JpaRepository<Recipie, Long> {
    Recipie findByUsername(String name);
}