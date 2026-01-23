import client.LoginCtrl;
import client.MyFXML;
import client.MyModule;
import client.SignUpCtrl;
import com.google.inject.Guice;
import com.google.inject.Injector;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.api.FxRobot;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.util.WaitForAsyncUtils.*;

import static com.google.inject.Guice.createInjector;
import static org.testfx.api.FxAssert.verifyThat;

@ExtendWith(ApplicationExtension.class)
public class SignupTest {

    //Injector
    private static final Injector INJECTOR = Guice.createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);

    private Stage stage;
    private Scene signupScene;

    /**
     * Method to lookup nodes in a scene from their label
     * //Lifted word for word from the testfx self study, and copied from LoginTest.java
     * @param scene the scene from which the node should be taken
     * @param id fxid of the wanted node, should be prefixed with a '#' sign
     * */
    @SuppressWarnings("unchecked")
    private <T> T lookup(Scene scene, String id){
        return (T) scene.lookup(id);
    }

    private Button button;

    /**
     * Method to initialise all screen elements for the tests to function.
     * //Lifted from the testfx self study and LoginTest.java with some changes
     * */
    @Start
    public void start(Stage stage){

        //init
        var scene = FXML.load(SignUpCtrl.class, "client", "signup.fxml");
        this.signupScene = new Scene(scene.getValue());

        stage.setTitle("MainSceneTest");
        stage.setScene(signupScene);
        stage.show();
    }


//    @Test
//    public void initTest(){
//        assertTrue(true);
//    }
}
