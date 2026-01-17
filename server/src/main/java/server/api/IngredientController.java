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
     * @param dto dto of ingredient to save
     * @return an ingredient
     */
    @PostMapping("/")
    public IngredientDTO addIngredient(@RequestBody IngredientDTO dto) {
        Ingredient entity = IngredientMapper.fromDTO(dto);
        Ingredient saved =  ingredientRepo.save(entity);
        return IngredientMapper.toDTO(saved);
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

    @DeleteMapping("/{id}")
    public void deleteIngredient(@PathVariable long id) {
        ingredientRepo.deleteById(id);
    }
}