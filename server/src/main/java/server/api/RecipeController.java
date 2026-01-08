package server.api;

import commons.Ingredient;
import commons.Recipe;
import commons.Recipe_Ingredient;
import org.springframework.web.bind.annotation.*;
import server.SearchRecipeService;
import server.database.RecipeRepository;
import server.database.IngredientRepository;
import commons.dto.AddIngredientToRecipeRequest;
import server.database.RecipeIngredientRepository;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeRepository recipeRepo;
    private final IngredientRepository ingredientRepo;
    private final RecipeIngredientRepository recipeIngredientRepo;
    private final SearchRecipeService searchService;

    public RecipeController(RecipeRepository recipeRepo, IngredientRepository ingredientRepo,
                            RecipeIngredientRepository recipeIngredientRepo, SearchRecipeService searchService) {
        this.recipeRepo = recipeRepo;
        this.ingredientRepo = ingredientRepo;
        this.recipeIngredientRepo = recipeIngredientRepo;
        this.searchService = searchService;
    }

    /**
     * Sends a get request to server which is then processed in server utils.
     * @param query terms used for searching
     * @return list of recipes in server.
     */
    @GetMapping("/")
    public List<Recipe> getAllRecipes(@RequestParam(name = "query", required = false) String query) {
        if(query == null || query.isBlank()) {
            return recipeRepo.findAll();
        }
        return searchService.searchByQuery(query);
    }

    @PostMapping("/")
    public Recipe addRecipe(@RequestBody Recipe recipe) {
        return recipeRepo.save(recipe);
    }

    @PostMapping("/{recipeId}/ingredients")
    public Recipe_Ingredient addIngredientToRecipe(
            @PathVariable long recipeId,
            @RequestBody AddIngredientToRecipeRequest request){
        Recipe recipe = recipeRepo.findById(recipeId).orElseThrow();
        Ingredient ingredient = ingredientRepo.findById(request.ingredientId).orElseThrow();

        if (request.amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        if (request.unit == null) {
            throw new IllegalArgumentException("Unit is required");
        }

        Recipe_Ingredient ri = new Recipe_Ingredient();
        ri.recipe = recipe;
        ri.ingredient = ingredient;
        ri.amount = request.amount;
        ri.unit = request.unit;

        return recipeIngredientRepo.save(ri);
    }

}
