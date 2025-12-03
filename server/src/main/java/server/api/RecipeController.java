package server.api;

import commons.Recipe;
import commons.Recipe;
import org.springframework.web.bind.annotation.*;
import server.SearchRecipeService;
import server.database.RecipeRepository;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeRepository recipeRepo;
    private final SearchRecipeService searchService;

    public RecipeController(RecipeRepository repo, SearchRecipeService searchService) {
        this.recipeRepo = repo;
        this.searchService = searchService;
    }

    /**
     * Sends a get request to server which is then processed in server utils.
     * @param query terms used for searching
     * @return list of recipes in server.
     */
    @GetMapping("/")
    public List<Recipe> getAllRecipes(@RequestParam(name = "query", required = false) String query) {
        if(query == null || query.equals("")) {
            return recipeRepo.findAll();
        }
        return searchService.searchByQuery(query);
    }

    @PostMapping("/")
    public Recipe addRecipe(@RequestBody Recipe recipe) {
        return recipeRepo.save(recipe);
    }
}
