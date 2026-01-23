package commons.dto.mappers;

import commons.Unit;
import commons.dto.UnitDTO;

public class UnitMapper {
    public static UnitDTO toDTO(Unit u) {
        if (u == null) return null;
        UnitDTO dto = new UnitDTO();
        dto.id = u.id;
        dto.name = u.name;
        dto.gramsFactor = u.gramsFactor;
        return dto;
    }
}