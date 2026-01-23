package server.api;

import commons.Unit;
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

    @PostMapping("/")
    public UnitDTO addUnit(@RequestBody UnitDTO dto) {
        Unit u = new Unit();
        u.name = dto.name;
        u.gramsFactor = dto.gramsFactor;
        Unit saved = unitRepo.save(u);

        UnitDTO out = new UnitDTO();
        out.id = saved.id;
        out.name = saved.name;
        out.gramsFactor = saved.gramsFactor;
        return out;
    }


    @GetMapping("/")
    public List<UnitDTO> getAllUnits() {
        return unitRepo.findAll().stream().map(UnitMapper::toDTO).toList();
    }
}
