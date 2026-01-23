package server.api;

import commons.dto.UnitDTO;
import commons.dto.mappers.UnitMapper;
import org.springframework.web.bind.annotation.*;
import server.database.UnitRepository;

import java.util.List;

@RestController
@RequestMapping("/api/units")
public class UnitController {

    private final UnitRepository unitRepo;

    public UnitController(UnitRepository unitRepo) {
        this.unitRepo = unitRepo;
    }

    @GetMapping("/")
    public List<UnitDTO> getAllUnits() {
        return unitRepo.findAll().stream().map(UnitMapper::toDTO).toList();
    }
}
