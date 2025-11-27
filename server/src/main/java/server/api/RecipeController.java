package server.api;

import commons.Recipe;

import jakarta.websocket.server.PathParam;
import jakarta.ws.rs.*;
import org.springframework.http.MediaType;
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




    @PutMapping(
            value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public Recipe update(@PathVariable("id") long id, @RequestBody Recipe updated) {
        
        Recipe existing = recipeRepo.findById(id).orElseThrow(() -> new NotFoundException("Recipe not found"));

        existing.name = updated.name;
        existing.steps = updated.steps;
        existing.ingredients = updated.ingredients;
        existing.cookingTools = updated.cookingTools;

        return recipeRepo.save(existing);
    }


}
