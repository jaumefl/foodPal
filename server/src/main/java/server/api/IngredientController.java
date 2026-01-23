package server.api;

import commons.Ingredient;
import commons.dto.IngredientDTO;
import commons.dto.mappers.IngredientMapper;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import server.database.IngredientRepository;
import server.database.RecipeIngredientRepository;
import server.service.IngredientService;

import java.util.List;

@RestController
@RequestMapping("/api/ingredients")
public class IngredientController {

    private final IngredientRepository ingredientRepo;
    private final IngredientService ingredientService;
    private final RecipeIngredientRepository recipeIngredientRepo;

    public IngredientController(IngredientRepository ingredientRepo,
                                IngredientService ingredientService,
                                RecipeIngredientRepository recipeIngredientRepo) {
        this.ingredientRepo = ingredientRepo;
        this.ingredientService = ingredientService;
        this.recipeIngredientRepo = recipeIngredientRepo;
    }

    @DeleteMapping("/{id}/everywhere")
    public void deleteIngredientEverywhere(@PathVariable long id) {
        ingredientService.deleteIngredientEverywhere(id);
    }


    /**
     * adds an ingredient
     * @param dto - the dto of the ingr to be added
     * @return - returns the result of the adding.
     */
    @PostMapping("/")
    public IngredientDTO addIngredient(@RequestBody IngredientDTO dto) {
        Ingredient entity = IngredientMapper.fromDTO(dto);
        Ingredient saved = ingredientRepo.save(entity);
        return IngredientMapper.toDTO(saved);
    }

    @PutMapping({"/{id}"})
    @Transactional
    public IngredientDTO updateIngredient(@PathVariable long id, @RequestBody IngredientDTO dto) {
        Ingredient existing = ingredientRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ingredient not found: " + id));

        existing.name = dto.name;
        existing.protein = dto.protein;
        existing.carbs = dto.carbs;
        existing.fat = dto.fat;
        existing.calories = dto.calories;
        existing.description = dto.description;

        Ingredient saved = ingredientRepo.save(existing);
        return IngredientMapper.toDTO(saved);
    }



    /**
     *
     * @return - returns all ingredients by using the repo
     */
    @GetMapping("/")
    @Transactional(readOnly = true)
    public List<IngredientDTO> getAllIngredients() {
        return ingredientRepo.findAll()
                .stream()
                .map(ing -> {
                    IngredientDTO dto = IngredientMapper.toDTO(ing);
                    dto.recipeCount = recipeIngredientRepo.countRecipesUsingIngredient(ing.id);
                    return dto;
                })
                .toList();
    }

    /**
     * deletes the ingredient by id
     * @param id - the id of the ingr to be deleted.
     */
    @DeleteMapping("/{id}")
    public void deleteIngredient(@PathVariable long id) {
        ingredientService.deleteIngredient(id);
    }
}
