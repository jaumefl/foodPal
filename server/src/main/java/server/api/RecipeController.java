package server.api;

import commons.Recipe;
import commons.Recipe;
import org.springframework.web.bind.annotation.*;
import server.database.RecipeRepository;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeRepository recipeRepo;

    public RecipeController(RecipeRepository repo) {
        this.recipeRepo = repo;
    }

    /**
     * Sends a get request to server which is then processed in server utils.
     * @return list of recipes in server.
     */
    @GetMapping("/")
    public List<Recipe> getAllRecipes() {
        return recipeRepo.findAll();
    }

    @PostMapping("/")
    public Recipe addRecipe(@RequestBody Recipe recipe) {
        return recipeRepo.save(recipe);
    }

}
