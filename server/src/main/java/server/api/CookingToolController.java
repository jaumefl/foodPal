package server.api;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import commons.CookingTool;
import server.database.CookingToolRepository;

import org.springframework.web.server.ResponseStatusException;


@RestController
@RequestMapping("/api/cooking-tools")
public class CookingToolController {

    private final CookingToolRepository repo;

    public CookingToolController(CookingToolRepository repo) {
        this.repo = repo;
    }

    @PostMapping
    public CookingTool create(@RequestBody CookingTool tool) {
        if (repo.existsByNameIgnoreCase(tool.getName())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Tool already exists"
            );
        }
        return repo.save(tool);
    }
}
