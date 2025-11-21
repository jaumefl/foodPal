package server.database;


import commons.Ingridient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IngredientRepository extends JpaRepository<Ingridient, Long> {
    Ingridient findByUsername(String name);
}