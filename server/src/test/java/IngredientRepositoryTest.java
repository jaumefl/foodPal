package server;

import commons.Ingredient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import server.database.IngredientRepository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

// SpringBoot annotation used for testing database layer,
// so it only loads JPA, entities, repos and H2
@DataJpaTest
public class IngredientRepositoryTest {

    //Spring easily creates an instance
    @Autowired
    private IngredientRepository repository;

    @Test
    void testSaveandFindIngredient(){
        Ingredient carrot = new Ingredient(1, 5, 5, false,
                true, true, "Carrot", "Vegetable present in many dishes",
                "Grocery store");

        Ingredient saved = repository.save(carrot);

        assertNotNull(saved.id);

        Ingredient foundIngredient = repository.findById(saved.id).orElse(null);
        assertNotNull(foundIngredient);

        assertEquals(1, foundIngredient.protein);
        assertEquals(5, foundIngredient.carbs);
        assertEquals(5, foundIngredient.fat);
        assertEquals("Carrot", foundIngredient.name);
        assertEquals("Vegetable present in many dishes", foundIngredient.description);
        assertEquals("Grocery store", foundIngredient.locations);
        assertTrue(foundIngredient.vegan);
        assertTrue(foundIngredient.vegetarian);
    }

    @Test
    void testFindAll() {
        Ingredient a = new Ingredient(1, 5, 5, false,true,true,
                "Carrot","Veggie","Store");
        Ingredient b = new Ingredient(3,2,1,false,true,true,
                "Lentils","Legumes","Market");

        repository.save(a);
        repository.save(b);

        List<Ingredient> result = repository.findAll();

        assertEquals(2, result.size());
    }
}
