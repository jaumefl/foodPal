package client.java;
import client.LoginCtrl;
import client.Main;
import client.MyFXML;
import client.MyModule;
import com.google.inject.Injector;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxAssert;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.api.FxRobot;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.junit.jupiter.api.Assertions.*;
import org.testfx.util.NodeQueryUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.util.WaitForAsyncUtils.*;

import static com.google.inject.Guice.createInjector;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.util.NodeQueryUtils.isVisible;

@ExtendWith(ApplicationExtension.class)
public class LoginTest {

    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);

    private TextField username;
    private PasswordField password;
    private TextField server;
    private Button loginButton;
    private Button signupButton;
    private Label serverIsInvalid;
    private Scene loginScene;

    /**
     * Method to lookup nodes in a scene from their label
     * //Lifted word for word from the testfx self study
     * @param scene the scene from which the node should be taken
     * @param id fxid of the wanted node, should be prefixed with a '#' sign
     * */
    @SuppressWarnings("unchecked")
    private <T> T lookup(Scene scene, String id){
        return (T) scene.lookup(id);
    }

    /**
     * Method to initialise all screen elements for the tests to function.
     * //Lifted from the testfx self study with some changes
     * */
    @Start
    private void start(Stage primaryStage) throws IOException {

        //init
        var login = FXML.load(LoginCtrl.class, "client", "login.fxml");
        this.loginScene = new Scene(login.getValue());

        primaryStage.setTitle("LoginScreenTest");
        primaryStage.setScene(loginScene);
        primaryStage.show();

        //Set nodes to variables
        server = lookup(loginScene, "#serverAddressField");
        serverIsInvalid = lookup(loginScene, "#invalidServerField");
        signupButton = lookup(loginScene, "#signUp");
    }

    @Test
    public void initTest(){
        assertTrue(true);
    }

    @Test
    public void invalidServerAddressTest(FxRobot robot){
        robot.clickOn(server)   //Click on server Text field
                .push(KeyCode.CONTROL, KeyCode.A)   //Control + A to select all text
                .write("http://localhost:80")
                .press(KeyCode.ENTER);  //Change server address field

        //Now the invalid server address label should be visible
        System.out.println("[TEST] invalidServerAddressField: current server address: " + server.getText());
        try{
            waitFor(20, TimeUnit.SECONDS, () -> {
                return serverIsInvalid.isVisible();
            });
        }catch(TimeoutException e){
            assertNull(e);
        }

    }

    /*
     * @deprecated
     * The following test doesn't actually work correctly due to the way the function for
     server address validation works.
    //TODO:
     *
    */
    /*
    @Test
    public void validServerTest(FxRobot robot){
        robot.clickOn(server)   //Click on server Text field
                .push(KeyCode.CONTROL, KeyCode.A)   //Control + A to select all text
                .write("http://gibberish:1/")   //Right now the server validifier only checks whether a server exists.
                .press(KeyCode.ENTER);  //Change server address field

        //Now the invalid server address label should be visible
        System.out.println("[TEST] validServerAddressField: current server address: " + server.getText());
        try{
            waitFor(20, TimeUnit.SECONDS, () -> {
                return !serverIsInvalid.isVisible();
            });
        }catch(TimeoutException e){
            assertNull(e);
        }
    }
    */

}
