package server.api;

import commons.Recipe;
import commons.Recipe;
import org.springframework.web.bind.annotation.*;
import server.database.RecipeRepository;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeRepository RecipeRepo;

    public RecipeController(RecipeRepository repo) {
        this.RecipeRepo = repo;
    }

    /**
     * sql query to find all recipes.
     * @return
     */
    @GetMapping("/")
    public List<Recipe> getAllRecipes() {
        return RecipeRepo.findAll();
    }
}
