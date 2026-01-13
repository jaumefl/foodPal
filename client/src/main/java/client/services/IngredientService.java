package client.services;

import client.utils.ServerUtils;
import commons.Ingredient;

import com.google.inject.Inject;
import commons.dto.IngredientDTO;

import java.util.List;

public class IngredientService {

    private final ServerUtils server;

    @Inject
    public IngredientService(ServerUtils server) {
        this.server = server;
    }

    /**
     * Returns all ingredients from the server.
     * @return A list with all the ingredients
     */
    public List<IngredientDTO> getAllIngredients() {
        return server.getAllIngredients();
    }

//    /**
//     * Adds a new ingredient through the server.
//     * @param ingredient The ingredient that is added.
//     * @return The ingredient as stored on the server, including its generated ID
//     */
//    public Ingredient addIngredient(Ingredient ingredient) {
//        return server.addIngredient(ingredient);
//    }

    public void removeIngredient(Ingredient ingredient) {
        server.removeIngredient(ingredient);
    }

    // In the future it might be useful to add update/delete ingredient
    // methods in this class. As we currently have no definition of those
    // in server utils, I am leaving this comment as a reminder for the future.
}
