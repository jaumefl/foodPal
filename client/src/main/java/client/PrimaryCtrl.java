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
    private Scene IngredientManagerEdit;
    private Scene userMangerScene;
    public LoginData loggedInUser; //Current user logged in.
    public Scene recipePopupScene;
    public Scene addRecipeScene;
    public MainSceneCtrl mainSceneCtrl;
    public IngredientManagerCtrl ingredientManagerCtrl;
    public Scene ingredientManagerScene;
    public Scene addIngredientScene;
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
     * Initializes some controllers and some scenes so it is the bridge between all scenes intereacting
     * @param stage a bean
     * @param login Login scene
     * @param main main scene
     * @param signUp sign up scene
     * @param userManger user manager scene
     * @param recipePopup recipe scene
     * @param addRecipe add recipe scene
     * @param ingredientManager ingredient manager scene
     * @param addIngredient add ingredient scene
     * @param EditPopUp edit popup scene
     * @param IngredientManagerEdit ingredient manager edit scene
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
                     Pair<EditPopUpCtrl, Parent> EditPopUp,
                     Pair<IngredientManagerEditCtrl, Parent> IngredientManagerEdit) {
        this.stage = stage;
        this.loginScene = new Scene(login.getValue());
        this.EditPopUp = new Scene(EditPopUp.getValue());
        this.EditPopUpCtrl=EditPopUp.getKey();
        this.mainScene = new Scene(main.getValue());
        this.mainSceneCtrl=main.getKey();
        this.ingredientManagerCtrl=ingredientManager.getKey();
        this.addRecipeCtrl=addRecipe.getKey();
        this.signUpScene=new Scene(signUp.getValue());
        this.userMangerScene=new Scene(userManger.getValue());
        this.recipePopupScene=new Scene(recipePopup.getValue());
        this.addRecipeScene=new Scene(addRecipe.getValue());
        this.ingredientManagerScene=new Scene(ingredientManager.getValue());
        this.addIngredientScene=new Scene(addIngredient.getValue());
        this.recipePopupCtrl=recipePopup.getKey();
        this.IngredientManagerEdit=new Scene(IngredientManagerEdit.getValue());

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
     * Shows Add recipe. Also refreshes the ingredient list.
     */
    public void showAddRecipe() {
        stage.setTitle("Adding recipe");
        addRecipeCtrl.refreshIngredientsList();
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
