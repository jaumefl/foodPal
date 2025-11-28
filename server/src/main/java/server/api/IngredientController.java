package server.api;


import commons.Ingredient;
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
        System.out.println("SERVER RECEIVED → " + ingredient.name + ", protein=" + ingredient.protein);
        Ingredient saved = ingredientRepo.save(ingredient);
        System.out.println("SERVER SAVED → id=" + saved.id);
        return saved;
    }




    /**
     * Gets list of ingredients from database
     * @return list of ingredients.
     */
    @GetMapping("/")
    public List<Ingredient> getAllIngredients() {
        return ingredientRepo.findAll();
    }
}