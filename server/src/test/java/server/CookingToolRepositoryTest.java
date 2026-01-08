package server;

import commons.CookingTool;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import server.database.CookingToolRepository;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@EntityScan(basePackages = "commons")
public class CookingToolRepositoryTest {
    @Autowired
    private CookingToolRepository repository;

    @Test
    void saveAndFindByNameIgnoreCase() {
        CookingTool tool = new CookingTool();
        tool.setName("Pan");
        tool.setDescription("A flat cooking pan");
        repository.save(tool);


        CookingTool found =
                repository.findByNameIgnoreCase("pan");

        assertNotNull(found);
        assertEquals("Pan", found.getName());
    }

    @Test
    void existsByNameIgnoreCase_works() {
        CookingTool tool = new CookingTool();
        tool.setName("KNIFE");
        tool.setDescription("A sharp kitchen knife");
        repository.save(tool);


        assertTrue(repository.existsByNameIgnoreCase("knife"));
        assertTrue(repository.existsByNameIgnoreCase("KNIFE"));
    }
}
