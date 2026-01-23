/*
 * Copyright 2021 Delft University of Technology
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package client.utils;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;


import java.net.ConnectException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


import com.google.inject.Inject;
import commons.LoginData;
import commons.Config;
import commons.Unit;
import commons.dto.*;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.core.MediaType;
import org.glassfish.jersey.client.ClientConfig;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;


public class ServerUtils {

    private String server;

    private ConfigUtils configUtils;
    private Config config;

    /**
     * Constructs a new ServerUtils instance and
     * initializes the server connection settings.
     * It reads the server configuration from the disk and
     * ensures the server URL is formatted correctly.
     *
     * @param configUtils The utility used for reading and writing configuration files,
     * injected by Guice.
     */
    @Inject
    public ServerUtils(ConfigUtils configUtils) {
        this.configUtils = configUtils;
        this.config = configUtils.read();

        System.out.println("user.home=" + System.getProperty("user.home"));
        System.out.println("loaded serverUrl=" + config.serverUrl);


        // Initialization logic moved from static block to constructor
        if (config.serverUrl == null || config.serverUrl.isEmpty()) {
            this.server = "http://localhost:8080/";
        } else {
            this.server = config.serverUrl;
        }

        if (!server.endsWith("/")) {
            server += "/";
        }
    }

    /**
     * Method that sets the server IP address to a given server IP and
     * saves it on the disk.
     *
     * @param serverIP The IP address of the server that should be
     *                 connected to in String format.
     * @return whether the given server IP address was a valid server.
     *
     */
    public boolean setServerAddress(String serverIP) {
        if (!serverIP.endsWith("/")) serverIP += "/";

        String tempServer = this.server;
        this.server = serverIP;

        if (isServerAvailable()) {    //Checks if the address that was put in is valid
            config.serverUrl = serverIP;    //saves address to disk
            configUtils.write(config);
            return true;
        }
        server = tempServer;        //Returns serverIP to original address
        return false;
    }




    /**
     * Checks the availability of the server by sending a request.
     * @return the status of the server in boolean value.
     */
    public boolean isServerAvailable() {
        try {
            ClientBuilder.newClient(new ClientConfig()) //
                    .target(server) //
                    .request(APPLICATION_JSON) //
                    .get();
        } catch (ProcessingException e) {
            if (e.getCause() instanceof ConnectException) {
                return false;
            }
        }
        return true;
    }

    /**
     * Registers a new user on the server with the provided data.
     * Sends a POST request to the signup endpoint with the login credentials.
     *
     * @param data the login data containing username and password for the new user
     * @return the object returned from the server containing user information
     */

    public LoginData signup(LoginData data) {
        var response = ClientBuilder.newClient()
                .target(server + "api/users/signup")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(data));

        if (response.getStatus() >= 200 && response.getStatus() <= 300) {
            return response.readEntity(LoginData.class);
        } else {
            throw new RuntimeException("Signup failed: " + response.getStatus());
        }
    }

    /**
     * Authenticates a user with the provided credentials.
     * Sends a POST request to the login endpoint and returns the
     * authenticated user's data.
     *
     * @param data the login data containing username and password
     * @return the object returned from the server upon successful authentication
     */
    public LoginData login(LoginData data) {
        var response = ClientBuilder.newClient()
                .target(server + "api/users/login")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(data));

        if (response.getStatus() >= 200 && response.getStatus() <= 300) {
            return response.readEntity(LoginData.class);
        }

        // convert error status into exceptions
        throw new RuntimeException("Login failed: " + response.getStatus());
    }

    /**
     * deletes user from database
     *
     * @param username the target used for deletion
     */
    public void deleteUser(String username) {
        var response=ClientBuilder.newClient()
                .target(server + "api/users/delete/" + username)
                .request()
                .delete();
        if (response.getStatus() != 200) {
            throw new RuntimeException("Delete failed: HTTP " + response.getStatus());
        }

    }


    public List<UnitDTO> getAllUnits() {
        UnitDTO[] array = ClientBuilder.newClient()
                .target(server + "api/units/")
                .request(MediaType.APPLICATION_JSON)
                .get(UnitDTO[].class);

        return Arrays.asList(array);
    }



    /**
     * Contacts server and asks for list of recipes.
     *
     * @param query the terms used for searching
     * @return - returns a list of all the recipes inside the database.
     */
    public List<RecipeDTO> getAllRecipes(String query) {
        return getAllRecipes(query, new ArrayList<>());
    }


    /**
     * Contacts server and asks for list of recipes.
     *
     * @param query the terms used for searching
     * @param languages the languages to filter by; when null or empty, no language filter is applied
     * @return - returns a list of all the recipes inside the database.
     */
    public List<RecipeDTO> getAllRecipes(String query, List<String> languages) {
        WebTarget target = ClientBuilder.newClient()
                .target(server + "api/recipes/")
                .queryParam("query", query);

        if (languages != null && !languages.isEmpty()) {
            for (String language : languages) {
                target = target.queryParam("languages", language);
            }
        }

        RecipeDTO[] array = target
                .request(MediaType.APPLICATION_JSON)
                .get(RecipeDTO[].class);

        return Arrays.asList(array);
    }

    /**
     * Adds recipe to server database.
     *
     * @param request recipe to request.
     * @return tells us if it can be added to the server
     */
    public RecipeDTO addRecipe(CreateRecipeRequest request) {
        return ClientBuilder.newClient()
                .target(server + "api/recipes/")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(request))
                .readEntity(RecipeDTO.class);
    }

    /**
     * Adds ingredient to a database through server.
     *
     * @param ingredient to add
     * @return sends a post request that adds recipe to /api/ingredients
     */
    public IngredientDTO addIngredient(IngredientDTO ingredient) {
        return ClientBuilder.newClient()
                .target(server + "api/ingredients/")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(ingredient))
                .readEntity(IngredientDTO.class);
    }
    /**
     * Updates ingredient in a database through server.
     *
     * @param ingredient to update
     * @return returns the updated ingredient from /api/ingredients/{id}
     */
    public IngredientDTO updateIngredient(IngredientDTO ingredient) {
        if (ingredient == null || ingredient.id == 0) {
            throw new IllegalArgumentException("Ingredient or ingredient.id is null");
        }

        var response = ClientBuilder.newClient()
                .target(server + "api/ingredients/" + ingredient.id)
                .request(MediaType.APPLICATION_JSON)
                .put(Entity.json(ingredient));

        if (response.getStatus() < 200 || response.getStatus() >= 300) {
            String body = "";
            try {
                body = response.readEntity(String.class);
            } catch (Exception ignored) {}
            throw new RuntimeException(
                    "Update ingredient failed: HTTP " + response.getStatus() + "\n" + body
            );
        }

        return response.readEntity(IngredientDTO.class);
    }

    /**
     * Removes an ingredient by getting its data through a request using the ingredient's id.
     * @param ingredientId
     */
    public void removeIngredient(long ingredientId) {
        ClientBuilder.newClient()
                .target(server + "api/ingredients/" + ingredientId)
                .request()
                .delete();
    }
    /**
     * Adds the usage of ingredients in recipes to the database
     * through server. Does not return anything because we do not
     * need the join entity back on the client.
     * @param recipeId ID of the recipe
     * @param ingredientId ID of the ingredient
     * @param amount Quantity of the ingredient in the recipe
     * @param unitId Measuring unit of the quantity.
     */
    public void addIngredientToRecipe(long recipeId, long ingredientId,
                                      double amount, long unitId) {
        System.out.println(">>> Calling addIngredientToRecipe REST endpoint");
        AddIngredientToRecipeRequest request = new AddIngredientToRecipeRequest();
        request.ingredientId = ingredientId;
        request.amount = (int)amount;
        request.unitId = unitId;

        var response = ClientBuilder.newClient()
                .target(server + "api/recipes/" + recipeId + "/ingredients")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(request));

        if (response.getStatus() < 200 || response.getStatus() >= 300) {
            throw new RuntimeException(
                    "Add ingredient failed: HTTP " + response.getStatus());
        }
    }

    /**
     * Searches database for all ingredients
     *
     * @return list of ingredients in a database
     */
    public List<IngredientDTO> getAllIngredients() {
        IngredientDTO[] array = ClientBuilder.newClient()
                .target(server + "api/ingredients/")
                .request(MediaType.APPLICATION_JSON)
                .get(IngredientDTO[].class);

        return Arrays.asList(array);
    }
    /**
     * Overwrites a recipe with a new recipe. Basically edits it.
     * @param id id of recipe to edit
     * @param request new recipe to override it with
     */
    public void updateRecipe(long id, CreateRecipeRequest request) {
        var response = ClientBuilder.newClient()
                .target(server + "api/recipes/" + id)
                .request(MediaType.APPLICATION_JSON)
                .put(Entity.json(request));

        if (response.getStatus() < 200 || response.getStatus() >= 300) {
            String body = "";
            try {
                body = response.readEntity(String.class);
            } catch (Exception ignored) {}
            throw new RuntimeException(
                    "Update recipe failed: HTTP " + response.getStatus() + "\n" + body
            );
        }
    }

    /**
     * Deletes the recipe by searching for its id in the database.
     * @param id - the id of the recipe.
     */
    public void deleteRecipe(long id) {
        // the url that it needs to access
        String url = server + "api/recipes/" + id;
        System.out.println("CLIENT DELETE " + url);

        // the actual delete
        var response = ClientBuilder.newClient()
                .target(url)
                .request()
                .delete();

        System.out.println("CLIENT STATUS " + response.getStatus());
        // if it didn't work then:
        if (response.getStatus() < 200 || response.getStatus() >= 300) {
            String body = "";
            try {
                body = response.readEntity(String.class);
            } catch (Exception ignored) {}
            throw new RuntimeException("Delete recipe failed: HTTP " + response.getStatus() + "\n" + body);
        }
    }

    /**
     * re-writes the user with new user.
     * @param user user to rewrite
     * @return updates user which is also input.
     */
    public LoginData updateUser(LoginData user) {

        var response = ClientBuilder.newClient()
                .target(server + "api/users/" + user.id)
                .request(MediaType.APPLICATION_JSON)
                .put(Entity.json(user));


        if (response.getStatus() != 200) {
            throw new RuntimeException("Server rejected update");
        }

        return response.readEntity(LoginData.class);
    }

    public void removeIngredientFromRecipe(long recipeId, long ingredientId) {
        var response = ClientBuilder.newClient()
                .target(server + "api/recipes/" + recipeId + "/ingredients/" + ingredientId)
                .request()
                .delete();

        if (response.getStatus() < 200 || response.getStatus() >= 300) {
            String body = "";
            try {
                body = response.readEntity(String.class);
            } catch (Exception ignored) {}
            throw new RuntimeException(
                    "Remove ingredient from recipe failed: HTTP " + response.getStatus() + "\n" + body
            );
        }
    }

    public void deleteIngredient(long id) {
        var response = ClientBuilder.newClient()
                .target(server + "api/ingredients/" + id)
                .request()
                .delete();

        if (response.getStatus() < 200 || response.getStatus() >= 300) {
            String body = "";
            try {
                body = response.readEntity(String.class);
            } catch (Exception ignored) {}
            throw new RuntimeException(
                    "Delete ingredient failed: HTTP " + response.getStatus() + "\n" + body
            );
        }
    }

    public void deleteIngredientEverywhere(long id) {
        ClientBuilder.newClient()
                .target(server)
                .path("api/ingredients/" + id + "/everywhere")
                .request()
                .delete();
    }

    public UnitDTO addUnit(UnitDTO dto) {
        return ClientBuilder.newClient()
                .target(server)
                .path("api/units/")
                .request()
                .post(Entity.entity(dto, MediaType.APPLICATION_JSON), UnitDTO.class);
    }


    public RecipeDTO getRecipeById(long id) {
        return ClientBuilder.newClient()
                .target(server)
                .path("api/recipes/" + id)
                .request()
                .get(RecipeDTO.class);
    }



}