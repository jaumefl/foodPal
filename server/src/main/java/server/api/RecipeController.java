package server.api;

import commons.Ingredient;
import commons.Recipe;
import commons.Recipe_Ingredient;
import commons.dto.CreateRecipeRequest;
import commons.dto.RecipeDTO;
import commons.dto.mappers.RecipeMapper;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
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
    public List<RecipeDTO> getAllRecipes(@RequestParam(name = "query", required = false) String query) {
        List<Recipe> recipes;

        if (query == null || query.isBlank()) {
            recipes = recipeRepo.findAll();
        } else {
            recipes = searchService.searchByQuery(query);
        }

        return recipes.stream()
                .map(RecipeMapper::toDTO)
                .toList();
    }

    @PostMapping("/")
    public RecipeDTO addRecipe(@RequestBody CreateRecipeRequest request) {

        Recipe recipe = new Recipe();
        recipe.name = request.name;
        recipe.steps = request.steps;

        if (request.loginData != null) {
            recipe.createdBy = request.loginData;
        }
        Recipe saved = recipeRepo.save(recipe);

        //This way, client NEVER sees a Recipe Entity, just the DTO
        //DTO returned immediately gives the Recipe ID
        return RecipeMapper.toDTO(saved);
    }

    @Transactional
    @PostMapping("/{recipeId}/ingredients")
    public Recipe_Ingredient addIngredientToRecipe(
            @PathVariable long recipeId,
            @RequestBody AddIngredientToRecipeRequest request){
        System.out.println(">>> addIngredientToRecipe called");
        System.out.println(">>> recipeId: " + recipeId);

        /**
         * When assigning ingredients to recipes, recipes need to be SAVED FIRST
         * in order for them to have a valid id. This should help remind us.
         */
        Recipe recipe = recipeRepo.findById(recipeId).
                orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Recipe Not Found:  " + recipeId
                ));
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
