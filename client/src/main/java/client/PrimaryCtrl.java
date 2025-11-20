package client;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;
public class PrimaryCtrl {

    private Stage stage;
    private Scene loginScene;
    private Scene mainScene;  // optional

    public void init(Stage stage,
                     Pair<LoginCtrl, Parent> login,
                     Pair<MainSceneCtrl, Parent> main) {
        this.stage = stage;
        this.loginScene = new Scene(login.getValue());
        this.mainScene = new Scene(main.getValue());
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
}
