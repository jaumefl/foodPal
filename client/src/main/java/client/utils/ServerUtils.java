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
import java.util.Arrays;
import java.util.List;


import commons.Ingredient;
import commons.LoginData;
import commons.Recipe;
import commons.Config;
import jakarta.ws.rs.core.MediaType;
import org.glassfish.jersey.client.ClientConfig;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;


public class ServerUtils {

    private static String SERVER;

    private static ConfigUtils configUtils = new ConfigUtils();
    private static Config config = configUtils.read();

    //Static block that loads the URL when the code starts
    static {
        if (config.serverUrl == null || config.serverUrl.isEmpty()) {
            SERVER = "http://localhost:8080/";
        } else {
            SERVER = config.serverUrl;
        }
        // Ensure trailing slash
        if (!SERVER.endsWith("/")) SERVER += "/";
    }



    /**
     * Method that sets the server IP address to a given server IP.
     *
     * @param serverIP The IP address of the server that should be connected to, in String format.
     * @return whether the given server IP address was a valid server.
     *
     */
    public boolean setServerAddress(String serverIP) {
        if (!serverIP.endsWith("/")) serverIP += "/";

        String tempServer = ServerUtils.SERVER;
        ServerUtils.SERVER = serverIP;

        if (isServerAvailable()) {    //Checks if the address that was put in is valid
            config.serverUrl = serverIP;    //saves address to disk
            configUtils.write(config);
            return true;
        }
        SERVER = tempServer;        //Returns serverIP to original address
        return false;
    }

    public boolean isServerAvailable() {
        try {
            ClientBuilder.newClient(new ClientConfig()) //
                    .target(SERVER) //
                    .request(APPLICATION_JSON) //
                    .get();
        } catch (ProcessingException e) {
            if (e.getCause() instanceof ConnectException) {
                return false;
            }
        }
        return true;
    }

    public LoginData signup(LoginData data) {
        var response = ClientBuilder.newClient()
                .target(SERVER + "api/users/signup")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(data));

        if (response.getStatus() >= 200 && response.getStatus() <= 300) {
            return response.readEntity(LoginData.class);
        } else {
            throw new RuntimeException("Signup failed: " + response.getStatus());
        }
    }

    public LoginData login(LoginData data) {
        var response = ClientBuilder.newClient()
                .target(SERVER + "api/users/login")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(data));

        if (response.getStatus() >= 200 && response.getStatus() <= 300) {
            return response.readEntity(LoginData.class);
        }

        // convert error status into exceptions
        throw new RuntimeException("Login failed: " + response.getStatus());
    }

    public void deleteUser(String username) {
        ClientBuilder.newClient()
                .target(SERVER + "api/users/delete/" + username)
                .request()
                .delete();
    }

    /**
     * Contacts server and asks for list of recipes.
     *
     * @param query the terms used for searching
     * @return - returns a list of all the recipes inside the database.
     */

    public List<Recipe> getAllRecipes(String query) {
        Recipe[] array = ClientBuilder.newClient()
                .target(SERVER + "api/recipes/")
                .queryParam("query", query)
                .request(MediaType.APPLICATION_JSON)
                .get(Recipe[].class);

        return Arrays.asList(array);
    }

    /**
     * Adds recipe to server database.
     *
     * @param recipe recipe to request.
     * @return tells us if it can be added to server
     */
    public Recipe addRecipe(Recipe recipe) {
        return ClientBuilder.newClient()
                .target(SERVER + "api/recipes/")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(recipe))
                .readEntity(Recipe.class);
    }

    /**
     * Adds ingredient to database through server.
     *
     * @param ingredient to add
     * @return sends a post request that adds recipie to /api/ingredients
     */
    public Ingredient addIngredient(Ingredient ingredient) {
        return ClientBuilder.newClient()
                .target(SERVER + "api/ingredients/")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(ingredient))
                .readEntity(Ingredient.class);
    }

    /**
     * Searches database for all ingredients
     *
     * @return list of ingredients in database
     */

    public List<Ingredient> getAllIngredients() {
        Ingredient[] array = ClientBuilder.newClient()
                .target(SERVER + "api/ingredients/")
                .request(MediaType.APPLICATION_JSON)
                .get(Ingredient[].class);

        return Arrays.asList(array);
    }

}