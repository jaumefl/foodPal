package server.controllers;

import commons.dto.ShoppingListItemDTO;
import commons.ShoppingListItem;
import commons.Ingredient;
import commons.Recipe;
import commons.LoginData;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import server.database.ShoppingListRepository;
import server.database.IngredientRepository;
import server.database.RecipeRepository;
import server.database.LoginDataRepository;

@RestController
@RequestMapping("/api/shoppingList")
public class ShoppingListController {

    @Autowired
    private ShoppingListRepository shoppingListRepo;

    @Autowired
    private IngredientRepository ingredientRepo;

    @Autowired
    private RecipeRepository recipeRepo;

    @Autowired
    private LoginDataRepository loginRepo;

    @PostMapping
    public ShoppingListItem add(@RequestBody ShoppingListItemDTO dto) {

        LoginData user = loginRepo.findById(dto.userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Ingredient ingredient = ingredientRepo.findById(dto.ingredientId)
                .orElseThrow(() -> new RuntimeException("Ingredient not found"));

        Recipe recipe = dto.recipeId != null
                ? recipeRepo.findById(dto.recipeId).orElse(null)
                : null;

        ShoppingListItem item = new ShoppingListItem();
        item.user = user;
        item.ingredient = ingredient;
        item.recipe = recipe;
        item.amount = dto.amount;
        item.unit = dto.unit;
        item.inShoppingList = true;

        return shoppingListRepo.save(item);
    }
}
