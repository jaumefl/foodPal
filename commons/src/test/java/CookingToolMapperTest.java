import commons.CookingTool;

import commons.dto.CookingToolDTO;
import commons.dto.mappers.CookingToolMapper;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CookingToolMapperTest {
    @Test
    void toDTO_mapsAllFields() {
        CookingTool tool = new CookingTool();
        tool.setId(1L);
        tool.setName("Pan");

        CookingToolDTO dto = CookingToolMapper.toDTO(tool);

        assertEquals(1L, dto.id);
        assertEquals("Pan", dto.name);
    }

    @Test
    void toEntity_mapsAllFields() {
        CookingToolDTO dto = new CookingToolDTO();
        dto.id = 2L;
        dto.name = "Oven";

        CookingTool tool = CookingToolMapper.toEntity(dto);

        assertEquals(2L, tool.getId());
        assertEquals("Oven", tool.getName());
    }
}
