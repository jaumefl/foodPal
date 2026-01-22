package client;

import commons.LoginData;
import commons.dto.RecipeDTO;
import client.model.RecipeIngredientDraft;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;

import java.util.ArrayList;
import java.util.List;

public class PrimaryCtrl {

    private Stage stage;
    private Scene loginScene;
    private Scene mainScene;
    private Scene signUpScene;
    private Scene orderScene;
    private Scene filterScene;
    private Scene userMangerScene;
    public LoginData loggedInUser; //Current user logged in.
    public Scene recipePopupScene;
    public Scene addRecipeScene;
    public MainSceneCtrl mainSceneCtrl;
    public IngredientManagerCtrl ingredientManagerCtrl;
    public Scene ingredientManagerScene;
    public Scene addIngredientScene;

    // ADDED FOR SHOPPING LIST FEATURE
    private Scene shoppingListScene;
    private ShoppingListCtrl shoppingListCtrl;
    public AddRecipeCtrl addRecipeCtrl;
    public RecipeDTO currentRecipeToAdd = new RecipeDTO();
    public List<RecipeIngredientDraft> currentIngredientsToAdd = new ArrayList<>();
    //I need this to not get comilation erros. This is to add.

    private Main appInstance;
    private String UILanguage;

    /**
     * Initializes the primary controller with all scenes.
     *
     * @param stage the main application stage
     * @param login the login scene/controller pair
     * @param main the main scene/controller pair
     * @param signUp the sign-up scene/controller pair
     * @param order the order scene/controller pair
     * @param filter the filter scene/controller pair
     * @param userManger the user management scene/controller pair
     * @param recipePopup the recipe popup scene/controller pair
     * @param addRecipe the add-recipe scene/controller pair
     * @param ingredientManager the ingredient manager scene/controller pair
     * @param addIngredient the add-ingredient scene/controller pair
     * @param shoppingList the shopping list scene/controller pair
     * @param appInstance the instance of the program
     */

    public void init(Stage stage,
                     Pair<LoginCtrl, Parent> login,
                     Pair<MainSceneCtrl, Parent> main,
                     Pair<SignUpCtrl, Parent> signUp,
                     Pair<OrderCtrl, Parent> order,
                     Pair<FilterCtrl,Parent> filter,
                     Pair<UserManagementCtrl, Parent> userManger,
                     Pair<RecipePopupCtrl, Parent> recipePopup,
                     Pair<AddRecipeCtrl, Parent> addRecipe,
                     Pair<IngredientManagerCtrl, Parent> ingredientManager,
                     Pair<AddIngredientCtrl, Parent> addIngredient,
                     Pair<ShoppingListCtrl, Parent> shoppingList,
                     Main appInstance) {

        this.appInstance = appInstance;
        this.stage = stage;
        this.mainSceneCtrl = main.getKey();
        this.ingredientManagerCtrl = ingredientManager.getKey();
        this.addRecipeCtrl=addRecipe.getKey();
        // SHOPPING LIST SCENE SETUP
        this.shoppingListCtrl = shoppingList.getKey();
        reloadFXMLPairs(
                login, main, signUp, order,
                filter, userManger, recipePopup, addRecipe,
                ingredientManager, addIngredient, shoppingList);

        showLogin();
        stage.show();
    }

    public void refreshRecipesInMainScene(){
        mainSceneCtrl.refreshRecipes("");
    }



    public void showLogin() {
        stage.setTitle("Login");
        stage.setScene(loginScene);
    }

    public void showMainMenu() {
        stage.setTitle("Main Menu");
        stage.setScene(mainScene);
        mainSceneCtrl.refreshRecipes("");
        mainSceneCtrl.clearDownloadRecipeData();
    }

    public void showSignup() {
        stage.setTitle("Sign Up");
        stage.setScene(signUpScene);
    }

    public void showOrder(){
        Stage popupStage = new Stage();
        popupStage.setTitle("Order");
        popupStage.setScene(orderScene);
        popupStage.show();
    }
    public void showFilter(){
        Stage popupStage = new Stage();
        popupStage.setTitle("Filter");
        popupStage.setScene(filterScene);
        popupStage.show();
    }

    public void showUserManagerScene() {
        stage.setTitle("UserManagerScene");
        stage.setScene(userMangerScene);
    }

    public void showRecipePopup() {
        stage.setTitle("RecipePopupScene");
        stage.setScene(recipePopupScene);
    }

    public void showAddRecipe() {
        stage.setTitle("Adding recipe");
        stage.setScene(addRecipeScene);
    }

    public void showAddRecipeClone(RecipeDTO recipe) {
        stage.setTitle("Cloning recipe");
        addRecipeCtrl.setCloneMode(recipe);
        showAddRecipe();
    }

    public void showAddRecipe(RecipeDTO recipeToEdit) {
        addRecipeCtrl.setEditMode(recipeToEdit);
        showAddRecipe(); // whatever you already have to switch scenes
    }

    public void showIngredientManager() {
        stage.setTitle("Looking at ingredient overview");
        stage.setScene(ingredientManagerScene);
    }

    public void showAddIngredient() {
        stage.setTitle("Adding ingredient");
        stage.setScene(addIngredientScene);
    }

    // NEW: SHOW SHOPPING LIST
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

    public void reloadFXMLPairs(Pair<LoginCtrl, Parent> login,
                                Pair<MainSceneCtrl, Parent> main,
                                Pair<SignUpCtrl, Parent> signUp,
                                Pair<OrderCtrl, Parent> order,
                                Pair<FilterCtrl,Parent> filter,
                                Pair<UserManagementCtrl, Parent> userManger,
                                Pair<RecipePopupCtrl, Parent> recipePopup,
                                Pair<AddRecipeCtrl, Parent> addRecipe,
                                Pair<IngredientManagerCtrl, Parent> ingredientManager,
                                Pair<AddIngredientCtrl, Parent> addIngredient,
                                Pair<ShoppingListCtrl, Parent> shoppingList){
        this.loginScene = new Scene(login.getValue());
        this.mainScene = new Scene(main.getValue());
        this.orderScene = new Scene(order.getValue());
        this.filterScene = new Scene(filter.getValue());
        this.signUpScene = new Scene(signUp.getValue());
        this.userMangerScene = new Scene(userManger.getValue());
        this.recipePopupScene = new Scene(recipePopup.getValue());
        this.addRecipeScene = new Scene(addRecipe.getValue());
        this.ingredientManagerScene = new Scene(ingredientManager.getValue());
        this.addIngredientScene = new Scene(addIngredient.getValue());
        // SHOPPING LIST SCENE SETUP
        this.shoppingListScene = new Scene(shoppingList.getValue());
    }

    /**
     * Calls the app to reload all FXML files after establishing
     * @param language the language that the UI should be changed to
     * */
    public void onLanguageSwitch(String language){

        appInstance.setUILanguage(language);
        appInstance.loadFXML(null);

        showMainMenu();
    }

    /**
     * Returns currently used language
     * @return String languageCode
     * */
    public String getUILanguage(){
        return appInstance.getUILanguage();
        /*  Supported langCodes
        * en
        * de
        * nl
        * */
    }
}
