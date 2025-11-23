package client;
import commons.LoginData;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;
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
    /**
     * To initialize PrimaryCtrl
     * @param stage
     * @param login
     * @param main
     * @param signUp
     * @param userManger
     * @param recipePopup
     */
    public void init(Stage stage,
                     Pair<LoginCtrl, Parent> login,
                     Pair<MainSceneCtrl, Parent> main,
                     Pair<SignUpCtrl, Parent> signUp,
                     Pair<UserManagementCtrl, Parent> userManger,
                        Pair<RecipePopupCtrl, Parent> recipePopup,
                     Pair<AddRecipeCtrl, Parent> addRecipe) {
        this.stage = stage;
        this.loginScene = new Scene(login.getValue());
        this.mainScene = new Scene(main.getValue());
        this.mainSceneCtrl=main.getKey();
        this.signUpScene=new Scene(signUp.getValue());
        this.userMangerScene=new Scene(userManger.getValue());
        this.recipePopupScene=new Scene(recipePopup.getValue());
        this.addRecipeScene=new Scene(addRecipe.getValue());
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
}
