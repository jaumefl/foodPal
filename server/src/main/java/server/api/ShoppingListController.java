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
    public ShoppingListItemDTO add(@RequestBody ShoppingListItemDTO dto) {

        LoginData user = loginRepo.findById(dto.userId).orElseThrow();
        Ingredient ingredient = ingredientRepo.findById(dto.ingredientId).orElseThrow();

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

        ShoppingListItem saved = shoppingListRepo.save(item);

        ShoppingListItemDTO result = new ShoppingListItemDTO();
        result.id = saved.id;
        result.userId = user.id;
        result.ingredientId = ingredient.id;
        result.ingredientName = ingredient.name;
        result.amount = saved.amount;
        result.unit = saved.unit;
        result.recipeId = recipe != null ? recipe.id : null;

        return result;
    }

}
