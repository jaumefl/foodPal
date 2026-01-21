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
package client;

import static com.google.inject.Guice.createInjector;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;

import client.ShoppingList.AddToShoppingAndPantryCtrl;
import ShoppingList.ShopIngredientsCtrl;
import ShoppingList.ShoppingListCtrl;
import com.google.inject.Injector;

import client.utils.ServerUtils;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);

    public static void main(String[] args) throws URISyntaxException, IOException {
        launch();
    }

    /**
     * Starts the application and initialize primary with all my fxml files.
     */
    @Override
    public void start(Stage primaryStage) throws Exception {

        var serverUtils = INJECTOR.getInstance(ServerUtils.class);
        if (!serverUtils.isServerAvailable()) {
            var msg = "Server needs to be started before the client, but it does not seem to be available. Shutting down.";
            System.err.println(msg);
            return;
        }

        var login = FXML.load(LoginCtrl.class, "client", "login.fxml");
        var main = FXML.load(MainSceneCtrl.class, "client", "mainScene.fxml");
        var signUp = FXML.load(SignUpCtrl.class, "client", "signup.fxml");
        var userManager = FXML.load(UserManagementCtrl.class, "client", "userManagment.fxml");
        var recipePopup = FXML.load(RecipePopupCtrl.class, "client", "recipePopup.fxml");
        var addRecipe = FXML.load(AddRecipeCtrl.class, "client", "addRecipe.fxml");
        var ingredientManager = FXML.load(IngredientManagerCtrl.class, "client", "ingredientManager.fxml");

        var addToShoppingAndPantry = FXML.load(AddToShoppingAndPantryCtrl.class, "client", "addToShoppingAndPantry.fxml");
        var addIngredient = FXML.load(AddIngredientCtrl.class, "client", "addIngredient.fxml");
        var order = FXML.load(OrderCtrl.class, "client", "order.fxml");
        var filter = FXML.load(FilterCtrl.class, "client", "filter.fxml");
        // ADDED FOR SHOPPING LIST FEATURE
        var shoppingList = FXML.load(ShoppingListCtrl.class, "client", "shoppingList.fxml");
        var shopIngredients = FXML.load(ShopIngredientsCtrl.class, "client", "ShopIngredientsPopup.fxml");

        var primary = INJECTOR.getInstance(PrimaryCtrl.class);
        primary.init(primaryStage,
                login, main, signUp, order, filter, userManager,
                recipePopup, addRecipe, ingredientManager, addIngredient,
                shoppingList,shopIngredients,addToShoppingAndPantry);

        primaryStage.show();
    }

    /**
     * Method to get the location in URL of a file.
     *
     * @param parts location of the file that needs its URL returned
     * @return URL of the file specified in parameters
     */
    //Needed for testfx to function.
    //Copied (almost) word for word from the testfx self study
    public static URL getLocation(String... parts) {
        var path = Path.of("", parts).toString();
        return Main.class.getClassLoader().getResource(path);
    }
}