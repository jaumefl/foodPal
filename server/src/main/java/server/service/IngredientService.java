package server.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import server.database.IngredientRepository;
import server.database.RecipeIngredientRepository;
import commons.Ingredient;

@Service
public class IngredientService {

    private final IngredientRepository ingredientRepo;
    private final RecipeIngredientRepository recipeIngredientRepo;

    public IngredientService(
            IngredientRepository ingredientRepo,
            RecipeIngredientRepository recipeIngredientRepo
    ) {
        this.ingredientRepo = ingredientRepo;
        this.recipeIngredientRepo = recipeIngredientRepo;
    }

    @Transactional
    public void deleteIngredientEverywhere(long ingredientId) {
        // remove from all recipes first (join table)
        recipeIngredientRepo.deleteByIngredient_Id(ingredientId);
        // then delete ingredient itself
        ingredientRepo.deleteById(ingredientId);
    }


    @Transactional
    public void deleteIngredient(long id) {

        if (!ingredientRepo.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Ingredient with id " + id + " not found"
            );
        }

        if (recipeIngredientRepo.existsByIngredient_Id(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ingredient with id " + id + " is used by one or more recipes"
            );
        }

        ingredientRepo.deleteById(id);
    }
}
