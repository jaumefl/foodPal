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
    public LoginData loggedInUser;
    public Scene recipePopupScene;


    public void init(Stage stage,
                     Pair<LoginCtrl, Parent> login,
                     Pair<MainSceneCtrl, Parent> main,
                     Pair<SignUpCtrl, Parent> signUp,
                     Pair<UserManagementCtrl, Parent> userManger,
                        Pair<RecipePopupCtrl, Parent> recipePopup) {
        this.stage = stage;
        this.loginScene = new Scene(login.getValue());
        this.mainScene = new Scene(main.getValue());
        this.signUpScene=new Scene(signUp.getValue());
        this.userMangerScene=new Scene(userManger.getValue());
        this.recipePopupScene=new Scene(recipePopup.getValue());
        showLogin();
        stage.show();
    }

    public void showLogin() {
        stage.setTitle("Login");
        stage.setScene(loginScene);
    }

    public void showMainMenu() {
        stage.setTitle("Main Menu");
        stage.setScene(mainScene); // load this like your red/blue scenes
    }

    public void showSignup() {
        stage.setTitle("Sign Up");
        stage.setScene(signUpScene);
    }

    public void showUserManagerScene() {
        stage.setTitle("UserManagerScene");
        stage.setScene(userMangerScene);
    }
    public void showRecipePopup() {
        stage.setTitle("RecipePopupScene");
        stage.setScene(recipePopupScene);
    }
}
