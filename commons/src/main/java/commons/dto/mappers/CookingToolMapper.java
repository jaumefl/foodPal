package commons.dto.mappers;

import commons.CookingTool;
import commons.dto.CookingToolDTO;

public class CookingToolMapper {

    /**
     * Converts a CookingTool instance to a DTO.
     * @param cookingTool The CookingTool that is converted to CookingToolDTO
     * @return The CookingToolDTO instance
     */
    public static CookingToolDTO toDTO(CookingTool cookingTool) {
        CookingToolDTO dto = new CookingToolDTO();
        dto.id = cookingTool.getId();
        dto.name = cookingTool.getName();
        dto.description = cookingTool.getDescription();
        return dto;
    }

    /**
     * Converts a CookingToolDTO instance to a CookingTool.
     * @param dto The CookingToolDTO that is converted to CookingTool
     * @return The CookingTool instance
     */
    public static CookingTool toEntity(CookingToolDTO dto) {
        CookingTool cookingTool = new CookingTool();
        cookingTool.setId(dto.id);
        cookingTool.setName(dto.name);
        cookingTool.setDescription(dto.description);
        return cookingTool;
    }
}
