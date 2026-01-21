import commons.dto.IngredientDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class IngredientDTOTest {

    @Test
    void ingredientDtoCanBeCreatedAndUsed() {
        IngredientDTO dto = new IngredientDTO();
        dto.id = 1L;
        dto.name = "Sugar";

        assertEquals(1L, dto.id);
        assertEquals("Sugar", dto.name);
    }

    @Test
    void ingredientDtoAllowsUnsetFields() {
        IngredientDTO dto = new IngredientDTO();

        assertEquals(0, dto.id);
        assertNull(dto.name);
        assertNull(dto.protein);
        assertNull(dto.fat);
        assertNull(dto.carbs);
        assertNull(dto.calories);
        assertNull(dto.description);
    }

}
