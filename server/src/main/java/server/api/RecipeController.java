package server.api;

import commons.Ingredient;
import commons.Recipe;
import commons.Recipe_Ingredient;
import commons.Unit;
import commons.dto.CreateRecipeRequest;
import commons.dto.RecipeDTO;
import commons.dto.mappers.RecipeMapper;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import server.database.UnitRepository;
import server.service.SearchRecipeService;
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
    private final UnitRepository unitRepo;

    public RecipeController(RecipeRepository recipeRepo, IngredientRepository ingredientRepo,
                            RecipeIngredientRepository recipeIngredientRepo, SearchRecipeService searchService,
                            UnitRepository unitRepo) {
        this.recipeRepo = recipeRepo;
        this.ingredientRepo = ingredientRepo;
        this.recipeIngredientRepo = recipeIngredientRepo;
        this.searchService = searchService;
        this.unitRepo = unitRepo;
    }

    /**
     * removes the ingredient from the recipe list
     * @param recipeId - recipe that you want to remove the ingredient from
     * @param ingredientId - ingredient that you want to remove.
     * @return - returns the specific status code of the operation (e.g. 204 instead of 200)
     */
    @DeleteMapping("/{recipeId}/ingredients/{ingredientId}")
    @Transactional
    public ResponseEntity<Void> removeIngredientFromRecipe(
            @PathVariable long recipeId,
            @PathVariable long ingredientId
    ) {
        // Ensure recipe exists (optional but gives cleaner 404)
        recipeRepo.findById(recipeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Recipe Not Found: " + recipeId
                ));

        // Find the join entity row
        Recipe_Ingredient ri = recipeIngredientRepo
                .findByRecipe_IdAndIngredient_Id(recipeId, ingredientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ingredient " + ingredientId + " not found in recipe " + recipeId
                ));

        recipeIngredientRepo.delete(ri);
        recipeIngredientRepo.flush(); // optional but consistent with your delete()

        return ResponseEntity.noContent().build();
    }



    /**
     * Sends a get request to server which is then processed in server utils.
     * @param query terms used for searching
     * @param languages languages to filter by
     * @return list of recipes in server.
     */
    @GetMapping("/")
    @Transactional(readOnly = true)
    public List<RecipeDTO> getAllRecipes(@RequestParam(name = "query", required = false) String query,
                                         @RequestParam(name = "languages", required = false) List<String> languages) {
        List<Recipe> recipes;

        if (query == null || query.isBlank()) {
            if (languages == null || languages.isEmpty()) {
                recipes = recipeRepo.findAll();
            } else {
                recipes = recipeRepo.findByLanguageInIgnoreCase(languages);
            }
        } else {
            if (languages == null || languages.isEmpty()) {
                recipes = searchService.searchByQuery(query);
            } else {
                recipes = searchService.searchByQueryAndLanguage(query, languages);
            }
        }

        return recipes.stream()
                .map(RecipeMapper::toDTO)
                .toList();
    }

    @PostMapping("/")
    public RecipeDTO addRecipe(@RequestBody CreateRecipeRequest request) {

        Recipe recipe = new Recipe();
        recipe.name = request.name;
        recipe.language = request.language;
        recipe.steps = request.steps;

        if (request.loginData != null) {
            recipe.createdBy = request.loginData;
        }
        Recipe saved = recipeRepo.save(recipe);

        //This way, client NEVER sees a Recipe Entity, just the DTO
        //DTO returned immediately gives the Recipe ID
        return RecipeMapper.toDTO(saved);
    }

    /**
     * searches for the id of a Recipe
     * @param id - the id of the said recipe
     * @return - returns the http status code of the operation
     */
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable long id) {
        Recipe r = recipeRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        r.createdBy = null; // breaks FK in the DB
        recipeRepo.saveAndFlush(r);

        recipeRepo.delete(r);
        recipeRepo.flush();

        return ResponseEntity.noContent().build();
    }


    /**
     * deletes a recipe
     * @param id - the id of the recipe
     * @param request - the type of request
     * @return - returns a RecipeDto
     */
    @PutMapping("/{id}")
    @Transactional
    public RecipeDTO updateRecipe(@PathVariable long id,
                                  @RequestBody CreateRecipeRequest request) {

        Recipe r = recipeRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Recipe Not Found: " + id
                ));

        r.name = request.name;
        r.language = request.language;
        r.steps = request.steps;

        if (request.loginData != null) {
            r.createdBy = request.loginData;
        }

        Recipe saved = recipeRepo.save(r);
        return RecipeMapper.toDTO(saved);
    }


    @Transactional
    @PostMapping("/{recipeId}/ingredients")
    public Recipe_Ingredient addIngredientToRecipe(
            @PathVariable long recipeId,
            @RequestBody AddIngredientToRecipeRequest request
    ) {
        Recipe recipe = recipeRepo.findById(recipeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Recipe Not Found: " + recipeId
                ));

        Ingredient ingredient = ingredientRepo.findById(request.ingredientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Ingredient Not Found: " + request.ingredientId
                ));

        Unit unit = unitRepo.findById(request.unitId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Unit Not Found: " + request.unitId
                ));

        if (request.amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        Recipe_Ingredient ri = new Recipe_Ingredient();
        ri.recipe = recipe;
        ri.ingredient = ingredient;
        ri.amount = request.amount;
        ri.unit = unit;

        return recipeIngredientRepo.save(ri);
    }

    @GetMapping("/{id}")
    public RecipeDTO getById(@PathVariable long id) {
        Recipe recipe = recipeRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Recipe Not Found: " + id
                ));

        return RecipeMapper.toDTO(recipe);
    }




}
