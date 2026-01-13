package client.services;

import client.utils.ServerUtils;
import commons.Recipe;

import com.google.inject.Inject;
import commons.dto.RecipeDTO;

import java.util.List;

///Service layer for all Recipe-related operations.
/// This class wraps ServerUtils to provide a cleaner abstraction for
/// controllers without changing any existing behavior
public class RecipeService {

    private final ServerUtils server;

    /**
     * Creates a new RecipeService using dependency injection.
     * @param server The ServerUtils instance used to communicate with the backend
     */
    @Inject
    public RecipeService(ServerUtils server) {
        this.server = server;
    }

    /**
     * Retrieves all recipes stored on the server. The empty string
     * makes it such that all recipes are retrieved (no specific queries)
     * @return A list of all recipes
     */
    public List<RecipeDTO> getAllRecipes() {
        return server.getAllRecipes("");
    }
//
//    /**
//     * Sends a new recipe to the server for creation.
//     * @param recipe The recipe to be added
//     * @return The recipe as stored on the server
//     */
//    public RecipeDTO addRecipe(Recipe recipe) {
//        return server.addRecipe(recipe);
//    }

    //In the future it might be useful to add update/delete recipes
    //methods in this class. As we currently have no definition of those
    //in server utils, I am leaving this comment as a reminder for the future.
}
