package commons.dto.mappers;

import commons.CookingTool;
import commons.dto.CookingToolDTO;

public class CookingToolMapper {
    public static CookingToolDTO toDTO(CookingTool cookingTool) {
        CookingToolDTO dto = new CookingToolDTO();
        dto.id = cookingTool.getId();
        dto.name = cookingTool.getName();
        dto.description = cookingTool.getDescription();
        return dto;
    }

    public static CookingTool toEntity(CookingToolDTO dto) {
        CookingTool cookingTool = new CookingTool();
        cookingTool.setId(dto.id);
        cookingTool.setName(dto.name);
        cookingTool.setDescription(dto.description);
        return cookingTool;
    }
}
