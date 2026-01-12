package server.api;


import commons.Ingredient;
import commons.dto.IngredientDTO;
import commons.dto.mappers.IngredientMapper;
import org.springframework.web.bind.annotation.*;
import server.database.IngredientRepository;

import java.util.List;

@RestController
@RequestMapping("/api/ingredients")
public class IngredientController {
    private final IngredientRepository ingredientRepo;

    public IngredientController(IngredientRepository repo) {
        this.ingredientRepo = repo;
    }

    /**
     * Goes to the repository and saves ingredient
     * @param ingredient ingredient to save
     * @return an ingredient
     */
    @PostMapping("/")
    public Ingredient addIngredient(@RequestBody Ingredient ingredient) {
        return ingredientRepo.save(ingredient);
    }

    /**
     * Gets list of ingredients from database
     * @return list of ingredients.
     */
    @GetMapping("/")
    public List<IngredientDTO> getAllIngredients() {

        return ingredientRepo.findAll()
                .stream()
                .map(IngredientMapper::toDTO)
                .toList();
    }
}