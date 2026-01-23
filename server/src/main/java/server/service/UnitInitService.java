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
        seed("g", 1.0);
        seed("kg", 1000.0);
        seed("pcs", 100.0);
        seed("pinch", 0.3);
        seed("teaspoon",  5.0);
        seed("tablespoon", 15.0);
        seed("cup", 250.0);
    }

    private void seed(String name, Double gramsFactor) {
        if (unitRepo.existsByNameIgnoreCase(name)) return;

        Unit u = new Unit(name, gramsFactor);
        unitRepo.save(u);
    }
}
