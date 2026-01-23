package client;

import client.ShoppingList.AddToShoppingAndPantryCtrl;
import ShoppingList.ShopIngredientsCtrl;
import ShoppingList.ShoppingListCtrl;
import client.utils.ServerUtils;
import commons.LoginData;
import commons.dto.RecipeDTO;
import client.model.RecipeIngredientDraft;
import commons.dto.RecipeIngredientDTO;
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
    private Scene addUnitScene;
    private FilterCtrl filterCtrl;
    private Scene userMangerScene;
    public LoginData loggedInUser; //Current user logged in.
    public Scene recipePopupScene;
    public Scene addRecipeScene;
    public MainSceneCtrl mainSceneCtrl;
    public IngredientManagerCtrl ingredientManagerCtrl;
    public Scene ingredientManagerScene;



    public Scene addToShopAndPantryScene;
    public AddToShoppingAndPantryCtrl addToShoppingAndPantryCtrl;


    public Scene addIngredientScene;

    // ADDED FOR SHOPPING LIST FEATURE
    private Scene shoppingListScene;
    private ShoppingListCtrl shoppingListCtrl;
    public AddRecipeCtrl addRecipeCtrl;
    public AddIngredientCtrl addIngredientCtrl;
    public ShopIngredientsCtrl shopIngredientsCtrl;
    public Scene shopIngredients;

    public AddUnitCtrl addUnitCtrl;


    private ServerUtils serverUtils;


    public RecipeDTO currentRecipeToAdd = new RecipeDTO();
    public List<RecipeIngredientDraft> currentIngredientsToAdd = new ArrayList<>();
    //I need this to not get comilation erros. This is to add.

    private Main appInstance;
    private String UILanguage;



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
                     Pair<AddUnitCtrl, Parent> addUnit,
                     Pair<AddIngredientCtrl, Parent> addIngredient,
                     Pair<ShoppingListCtrl, Parent> shoppingList,
                     Pair<ShopIngredientsCtrl, Parent> shopIngredients,
                     Pair<AddToShoppingAndPantryCtrl, Parent> addToShopAndPantry,
                     Main appInstance
    ) {


        this.appInstance = appInstance;
        this.filterCtrl=filter.getKey();
        this.addIngredientCtrl=addIngredient.getKey();
        this.stage = stage;
        this.mainSceneCtrl = main.getKey();
        this.ingredientManagerCtrl = ingredientManager.getKey();
        this.addRecipeCtrl=addRecipe.getKey();
        this.addUnitCtrl = addUnit.getKey();
        // SHOPPING LIST SCENE SETUP
        this.shoppingListCtrl = shoppingList.getKey();
        this.shopIngredientsCtrl = shopIngredients.getKey();


        this.addToShoppingAndPantryCtrl=addToShopAndPantry.getKey();
        reloadFXMLPairs(
                login, main, signUp, order,
                filter, userManger, recipePopup, addRecipe,
                ingredientManager, addIngredient, addUnit, shoppingList,shopIngredients,addToShopAndPantry);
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
        filterCtrl.loadPantryIngredients();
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
        addRecipeCtrl.refreshIngredientsList();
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

    public void showEditIngredient(commons.dto.IngredientDTO ingredient) {
        stage.setTitle("Editing ingredient");
        addIngredientCtrl.setEditMode(ingredient);
        stage.setScene(addIngredientScene);
    }

    public void showAddIngredient() {
        stage.setTitle("Adding ingredient");
        addIngredientCtrl.setCreateMode();
        stage.setScene(addIngredientScene);
    }
    public void showAddShoppingAndPantry() {
        stage.setTitle("Adding ingredient");
        stage.setScene(addToShopAndPantryScene);
    }
    // NEW: SHOW SHOPPING LIST
    public void showShoppingList() {
        stage.setTitle("Shopping List");
        shoppingListCtrl.refresh();
        stage.setScene(shoppingListScene);
    }

    public void showAddUnit() {
        stage.setTitle("Adding unit");
        addUnitCtrl.setCreateMode();
        stage.setScene(addUnitScene);
    }





    public void openShopping(RecipeDTO recipeDTO) {
        shopIngredientsCtrl.setRecipe(recipeDTO);

        Stage popupStage = new Stage();
        popupStage.setTitle("Shopping");
        popupStage.setScene(shopIngredients);
        popupStage.initOwner(stage);
        popupStage.show();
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
                                Pair<AddUnitCtrl, Parent> addUnit,
                                Pair<ShoppingListCtrl, Parent> shoppingList,
                                Pair<ShopIngredientsCtrl, Parent> shopIngredients,
                                Pair<AddToShoppingAndPantryCtrl, Parent> addToShopAndPantry
    ){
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
        this.addUnitScene = new Scene(addUnit.getValue());
        // SHOPPING LIST SCENE SETUP
        this.shoppingListScene = new Scene(shoppingList.getValue());
        this.addToShopAndPantryScene = new Scene(addToShopAndPantry.getValue());
        this.shopIngredients=new Scene(shopIngredients.getValue());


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
     * Method for an IngredientManagerCtrl to make use of the regular add mode for
     * adding ingredients in a recipe.
     */
    public void showIngredientManagerForAdd() {
        ingredientManagerCtrl.openAddMode();
        showIngredientManager();
    }

    /**
     * Method for an IngredientManagerCtrl to make use of the edit mode for editing
     * ingredients in a recipe.
     * @param recipeIngredientDraft The ingredient in the recipe to be changed.
     */
    public void editRecipeIngredient(RecipeIngredientDraft recipeIngredientDraft){
        ingredientManagerCtrl.openEditMode(recipeIngredientDraft);
        showIngredientManager();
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
