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

import client.utils.ConfigUtils;
import com.google.inject.Injector;
import client.ShoppingList.AddToShoppingAndPantryCtrl;
import ShoppingList.ShopIngredientsCtrl;
import ShoppingList.ShoppingListCtrl;
import client.utils.ServerUtils;
import commons.Config;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.util.Pair;
import javafx.stage.Stage;

public class Main extends Application {

    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);

    private String UILanguage;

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

        UILanguage = getLanguageFromConfig();
        if(UILanguage == null){ UILanguage = "en";}
        /*
        Supported Language codes:
            "nl"
            "de"
            "en"
        */
        loadFXML(primaryStage);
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

    /**
     * Gets the String format of the language code currently stored in config.
     * @return String langCode
     * */
    public String getLanguageFromConfig(){
        var configUtils = INJECTOR.getInstance(ConfigUtils.class);
        return configUtils.read().language;
    }

    /**
     * Reloads/initializes the UI based on any languages used by the program.
     * @param primaryStage if not null, then this will initialize all fxml based on said stage,
    otherwise will simply update.
     * */
    public void loadFXML(Stage primaryStage){

        var login = FXML.load(LoginCtrl.class, UILanguage, "client", "login.fxml");
        var main = FXML.load(MainSceneCtrl.class, UILanguage, "client", "mainScene.fxml");
        var signUp = FXML.load(SignUpCtrl.class, UILanguage, "client", "signup.fxml");
        var userManager = FXML.load(UserManagementCtrl.class, UILanguage, "client", "userManagment.fxml");
        var recipePopup = FXML.load(RecipePopupCtrl.class, UILanguage, "client", "recipePopup.fxml");
        var addRecipe = FXML.load(AddRecipeCtrl.class, UILanguage, "client", "addRecipe.fxml");
        var ingredientManager = FXML.load(IngredientManagerCtrl.class,
                UILanguage, "client", "ingredientManager.fxml");
        var addIngredient = FXML.load(AddIngredientCtrl.class, UILanguage, "client", "addIngredient.fxml");
        var order = FXML.load(OrderCtrl.class, UILanguage, "client", "order.fxml");
        var filter = FXML.load(FilterCtrl.class, UILanguage, "client", "filter.fxml");

        var shoppingList = FXML.load(ShoppingListCtrl.class,UILanguage, "client", "shoppingList.fxml");
        var shopIngredients = FXML.load(ShopIngredientsCtrl.class,UILanguage, "client", "ShopIngredientsPopup.fxml");

        var addToShoppingAndPantry = FXML.load(AddToShoppingAndPantryCtrl.class,UILanguage, "client", "addToShoppingAndPantry.fxml");
        var primary = INJECTOR.getInstance(PrimaryCtrl.class);

        if(primaryStage == null){
            System.out.println("Reloading UI");
            primary.reloadFXMLPairs(
                    login, main, signUp, order,
                    filter, userManager, recipePopup, addRecipe,
                    ingredientManager, addIngredient, shoppingList,shopIngredients,addToShoppingAndPantry);
        }else{
            System.out.println("Initializing UI");
            primary.init(primaryStage,
                    login, main, signUp, order, filter, userManager,
                    recipePopup, addRecipe, ingredientManager, addIngredient,
                    shoppingList,shopIngredients,addToShoppingAndPantry, this);

            primaryStage.show();
        }
    }

    /**
     * Sets value of UI's language
     * @param language the language to switch to
     * */
    public void setUILanguage(String language){
        this.UILanguage = language;
    }

    /**
     * Returns the language currently in use
     * @return String languageCode
     * */
    public String getUILanguage(){
        return this.UILanguage;
    }
}