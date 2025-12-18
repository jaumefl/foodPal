package server.database;

import commons.CookingTool;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CookingToolRepository extends JpaRepository<CookingTool, Long> {
    CookingTool findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}
