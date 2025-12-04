package client;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.LoginData;
import commons.Recipe;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;

import java.util.ArrayList;

public class PrimaryCtrl {

    private Stage stage;
    private Scene loginScene;
    private Scene mainScene;
    private Scene signUpScene;
    private Scene userMangerScene;
    public LoginData loggedInUser; //Current user logged in.
    public Scene recipePopupScene;
    public Scene addRecipeScene;
    public MainSceneCtrl mainSceneCtrl;
    public IngredientManagerCtrl ingredientManagerCtrl;
    public Scene ingredientManagerScene;
    public Scene addIngredientScene;
    private Scene shoppingListScene;
    private ShoppingListCtrl shoppingListCtrl;
    private Scene IngredientManagerEdit;

    public Scene EditPopUp;
    public Recipe currentRecipeToEdit = new Recipe("", new ArrayList<>(),new ArrayList<>(),new ArrayList<>(), null); //I need this to not get comilation erros
    public AddRecipeCtrl addRecipeCtrl;
    public RecipePopupCtrl recipePopupCtrl;
    public EditPopUpCtrl EditPopUpCtrl;


    private final ServerUtils server;
    @Inject
    public PrimaryCtrl(ServerUtils server) {
        this.server = server;
    }

    /**
     * initializes the primary control for injecetions
     * @param stage
     * @param login the login
     * @param main the main scene
     * @param signUp the signup
     * @param userManger the user manager
     * @param recipePopup the pop up for the recipie
     * @param addRecipe the place to add a recipe
     * @param ingredientManager the ingredient manager
     * @param addIngredient the place to add ingredients.
     */
    public void init(Stage stage,
                     Pair<LoginCtrl, Parent> login,
                     Pair<MainSceneCtrl, Parent> main,
                     Pair<SignUpCtrl, Parent> signUp,
                     Pair<UserManagementCtrl, Parent> userManger,
                     Pair<RecipePopupCtrl, Parent> recipePopup,
                     Pair<AddRecipeCtrl, Parent> addRecipe,
                     Pair<IngredientManagerCtrl, Parent> ingredientManager,
                     Pair<AddIngredientCtrl, Parent> addIngredient,
                     Pair<ShoppingListCtrl, Parent> shoppingList,
                     Pair<EditPopUpCtrl, Parent> EditPopUp,
                     Pair<IngredientManagerEditCtrl, Parent> IngredientManagerEdit) {
        this.stage = stage;
        this.loginScene = new Scene(login.getValue());
        this.mainScene = new Scene(main.getValue());
        this.mainSceneCtrl=main.getKey();
        this.ingredientManagerCtrl=ingredientManager.getKey();
        this.signUpScene=new Scene(signUp.getValue());
        this.userMangerScene=new Scene(userManger.getValue());
        this.recipePopupScene=new Scene(recipePopup.getValue());
        this.addRecipeScene=new Scene(addRecipe.getValue());
        this.ingredientManagerScene=new Scene(ingredientManager.getValue());
        this.addIngredientScene=new Scene(addIngredient.getValue());
        this.addRecipeCtrl=addRecipe.getKey();
        this.EditPopUp=new Scene(EditPopUp.getValue());
        this.EditPopUpCtrl=EditPopUp.getKey();

        this.recipePopupCtrl=recipePopup.getKey();
        this.IngredientManagerEdit=new Scene(IngredientManagerEdit.getValue());
        this.shoppingListScene = new Scene(shoppingList.getValue());
        this.shoppingListCtrl = shoppingList.getKey();

        showLogin();
        stage.show();
    }
    /**
     * Shows login
     */
    public void showLogin() {
        stage.setTitle("Login");
        stage.setScene(loginScene);
    }

    /**
     * Shows main menu
     */
    public void showMainMenu() {
        stage.setTitle("Main Menu");
        stage.setScene(mainScene); // load this like your red/blue scenes
    }

    /**
     * Shows sign up
     */
    public void showSignup() {
        stage.setTitle("Sign Up");
        stage.setScene(signUpScene);
    }

    /**
     * Shows user manager screen
     */
    public void showUserManagerScene() {
        stage.setTitle("UserManagerScene");
        stage.setScene(userMangerScene);
    }

    /**
     * Shows recipe popup
     */
    public void showRecipePopup() {
        stage.setTitle("RecipePopupScene");
        stage.setScene(recipePopupScene);
    }

    /**
     * Shows Add recipe
     */
    public void showAddRecipe() {
        stage.setTitle("Adding recipe");
        stage.setScene(addRecipeScene);
    }
    /**
     * Shows ingredients overview
     */
    public void showIngredientManager() {
        stage.setTitle("Looking at ingredient overview");
        stage.setScene(ingredientManagerScene);
    }
    /**
     * Shows ingredients to add
     */
    public void showAddIngredient() {
        stage.setTitle("Adding ingredient");
        stage.setScene(addIngredientScene);
    }

    public void showShoppingList() {
        stage.setTitle("Shopping List");
        stage.setScene(shoppingListScene);
    }
    /**
     * Adds an ingredient description to the shopping list scene.
     *
     * @param ingredientDescription the description of the ingredient to add
     */
    public void addIngredientToShoppingList(String ingredientDescription) {
        if (shoppingListCtrl != null) {
            shoppingListCtrl.addItemFromRecipe(ingredientDescription);
        }
    }
    public void openEditPopup(Recipe recipe) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/client/EditPopUp.fxml")
            );

            loader.setControllerFactory(c -> new EditPopUpCtrl(this, server));

            Parent root = loader.load();
            EditPopUpCtrl ctrl = loader.getController();
            ctrl.loadRecipe(recipe);
            ctrl.setStage(new Stage());  // set popupStage so ctrl can close it

            Stage popupStage = ctrl.getStage();
            popupStage.setTitle("Edit Recipe");
            popupStage.setScene(new Scene(root));
            popupStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void openIngredientEditorForRecipe(Recipe recipe) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/client/IngredientManagerEdit.fxml")
            );

            // Inject controller with PrimaryCtrl + ServerUtils
            loader.setControllerFactory(c ->
                    new IngredientManagerEditCtrl(this, server, recipe)
            );

            Parent root = loader.load();
            IngredientManagerEditCtrl ctrl = loader.getController();

            Stage popup = new Stage();
            popup.setTitle("Select Ingredients");
            popup.setScene(new Scene(root));
            popup.setResizable(false);

            ctrl.setStage(popup);  // so controller can close it later
            popup.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
