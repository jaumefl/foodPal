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

import com.google.inject.Injector;

import client.utils.ServerUtils;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.util.Pair;

public class Main extends Application {

	private static final Injector INJECTOR = createInjector(new MyModule());
	private static final MyFXML FXML = new MyFXML(INJECTOR);

	public static void main(String[] args) throws URISyntaxException, IOException {
		launch();
	}

    /**
     * Starts the application and initialize primary with all my fxml files.
     * @param primaryStage
     * @throws Exception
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
        var userManger = FXML.load(UserManagementCtrl.class, "client", "userManagment.fxml");
        var recipePopup = FXML.load(RecipePopupCtrl.class, "client", "recipePopup.fxml");
        var addRecipe = FXML.load(AddRecipeCtrl.class, "client", "addRecipe.fxml");
        var ingredientManager = FXML.load(IngredientManagerCtrl.class, "client", "ingredientManager.fxml");
        var addIngredient = FXML.load(AddIngredientCtrl.class, "client", "addIngredient.fxml");
        var primary = INJECTOR.getInstance(PrimaryCtrl.class);
        var shoppingList = FXML.load(ShoppingListCtrl.class, "client", "shoppingList.fxml");
        var EditPopUp = FXML.load(EditPopUpCtrl.class, "client", "EditPopUp.fxml");
        var IngredientManagerEdit = FXML.load(IngredientManagerEditCtrl.class, "client", "IngredientManagerEdit.fxml");


        primary.init(primaryStage, login, main,signUp,userManger,recipePopup,addRecipe,ingredientManager, addIngredient,shoppingList,EditPopUp,IngredientManagerEdit);



        primaryStage.show();
	}
}