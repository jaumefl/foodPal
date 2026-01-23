import commons.Ingredient;
import commons.dto.IngredientDTO;
import commons.dto.mappers.IngredientMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class IngredientMapperTest {

    @Test
    void ingredientIsMappedToDtoCorrectly() {
        Ingredient ingredient = new Ingredient();
        ingredient.id = 5;
        ingredient.name = "Salt";

        IngredientDTO dto = IngredientMapper.toDTO(ingredient);

        assertEquals(5, dto.id);
        assertEquals("Salt", dto.name);
    }

    @Test
    void dtoIsMappedToIngredientCorrectly() {
        IngredientDTO dto = new IngredientDTO();
        dto.id = 3;
        dto.name = "Pepper";

        Ingredient ingredient = IngredientMapper.fromDTO(dto);

        assertEquals(3, ingredient.getId());
        assertEquals("Pepper", ingredient.name);
    }

    @Test
    void mappingNullIngredientReturnsNull() {
        assertNull(IngredientMapper.toDTO(null));
    }

    @Test
    void toDtoMapsAllFieldsCorrectly() {
        Ingredient ingredient = new Ingredient();
        ingredient.id = 5;
        ingredient.name = "Tomato";
        ingredient.protein = 1;
        ingredient.carbs = 4;
        ingredient.fat = 0;
        ingredient.description = "Fresh tomato";

        IngredientDTO dto = IngredientMapper.toDTO(ingredient);

        assertNotNull(dto);
        assertEquals(5, dto.id);
        assertEquals("Tomato", dto.name);
        assertEquals(1, dto.protein);
        assertEquals(4, dto.carbs);
        assertEquals(0, dto.fat);
        assertEquals("Fresh tomato", dto.description);
    }

    @Test
    void fromDtoMapsAllFieldsCorrectly() {
        IngredientDTO dto = new IngredientDTO();
        dto.id = 7;
        dto.name = "Cheese";
        dto.protein = 25;
        dto.carbs = 1;
        dto.fat = 33;
        dto.description = "Aged cheese";

        Ingredient ingredient = IngredientMapper.fromDTO(dto);

        assertNotNull(ingredient);
        assertEquals(7, ingredient.id);
        assertEquals("Cheese", ingredient.name);
        assertEquals(25, ingredient.protein);
        assertEquals(1, ingredient.carbs);
        assertEquals(33, ingredient.fat);
        assertEquals("Aged cheese", ingredient.description);
    }

}
