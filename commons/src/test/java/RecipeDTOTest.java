import commons.dto.RecipeDTO;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class RecipeDTOTest {

    @Test
    void recipeDtoCanBeUsed() {
        RecipeDTO dto = new RecipeDTO();
        dto.id = 1L;
        dto.name = "Pasta";
        dto.ingredients = new ArrayList<>();

        assertEquals("Pasta", dto.name);
        assertNotNull(dto.ingredients);
        assertTrue(dto.ingredients.isEmpty());
    }

    @Test
    void recipeDtoAllowsNullIngredientList() {
        RecipeDTO dto = new RecipeDTO();
        dto.name = "Empty";

        assertNull(dto.ingredients);
    }
}
