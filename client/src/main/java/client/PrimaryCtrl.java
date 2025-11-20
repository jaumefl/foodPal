package client;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Pair;
public class PrimaryCtrl {
    private Stage primaryStage;
    private Scene redScene;
    private Scene blueScene;
    public void init ( Stage primaryStage , Pair < RedCtrl , Parent > red , Pair < BlueCtrl , Parent > blue ) {
        this.primaryStage = primaryStage;
        this.redScene = new Scene(red.getValue ());
        this.blueScene = new Scene(blue.getValue ());
        showRed();
        primaryStage.show ();
    }
    public void showRed () {
        primaryStage.setTitle("Red!");
        primaryStage.setScene(redScene);
    }
    public void showBlue () {
        primaryStage.setTitle("Blue!");
        primaryStage.setScene(blueScene);
    }
}