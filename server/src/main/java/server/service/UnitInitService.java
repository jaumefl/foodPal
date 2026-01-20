package server.services;

import commons.Unit;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import server.database.UnitRepository;

@Service
public class UnitInitService {

    private final UnitRepository unitRepo;

    public UnitInitService(UnitRepository unitRepo) {
        this.unitRepo = unitRepo;
    }

    @PostConstruct
    public void init() {
        seed("g", "MASS", 1.0);
        seed("kg", "MASS", 1000.0);
        seed("pcs", "COUNT", null);
        seed("pinch", "OTHER", null);
        seed("teaspoon", "OTHER", null);
        seed("tablespoon", "OTHER", null);
        seed("cup", "OTHER", null);
    }

    private void seed(String name, String category, Double gramsFactor) {
        if (unitRepo.existsByNameIgnoreCase(name)) return;

        Unit u = new Unit(name, category, gramsFactor);
        unitRepo.save(u);
    }
}
