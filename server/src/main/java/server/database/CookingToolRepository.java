package server.database;

import commons.CookingTool;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CookingToolRepository extends JpaRepository<CookingTool, Long> {
    CookingTool findByName(String name);
    boolean existsByName(String name);
}
