import client.*;
import com.google.inject.Guice;
import com.google.inject.Injector;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.Stack;

import static com.google.inject.Guice.createInjector;
import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.assertions.api.Assertions.assertThat;

@ExtendWith(ApplicationExtension.class)
public class MainSceneTest {

    //Injector
    private static final Injector INJECTOR = Guice.createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);
    private static final FXMLLoader FXML_LOADER = new FXMLLoader();

    private Stage stage;

    private Scene mainScene;
    private Button manageAccountButton;
    private Button filterButton;
    private Button addRecipeButton;
    private Button searchRecipeButton;
    private Button orderButton;
    private TextField searchRecipeField;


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

    /**
     * Method to initialise all screen elements for the tests to function.
     * //Lifted from the testfx self study and LoginTest.java with some changes
     * */
    @Start
    private void start(Stage primaryStage) throws IOException {

        //init
        //TODO: For some reason mainScene is fucked when used with the myFXML load
        //temporarily put signupctrl instead of mainscenectrl
        var main = FXML.load(SignUpCtrl.class, "client", "signup.fxml");
        this.mainScene = new Scene(main.getValue());

        primaryStage.setTitle("MainSceneTest");
        primaryStage.setScene(mainScene);
        primaryStage.show();

        //Set stage variable which is needed for detecting scene changes
        stage = primaryStage;

        //Set values for scene elements
        manageAccountButton = lookup(mainScene, "#manageAccountButton");
        //filterButton = lookup(mainScene, "#filterButton"); NOT ACTUALLY USED YET
        addRecipeButton = lookup(mainScene, "#addRecipeButton");
        searchRecipeButton = lookup(mainScene, "#searchRecipeButton");
        orderButton = lookup(mainScene, "#orderButton");
        searchRecipeField = lookup(mainScene, "#searchField");

    }

//    @Test
//    public void initTest(){
//        assertTrue(true);
//    }

    /*
    @Test
    public void manageAccountButtonSwitchesSceneTest(FxRobot robot){

        Parent rootNode = mainScene.getRoot();

        //Change scene
        robot.clickOn(manageAccountButton);

        //Assert that there is no manageAccountButton node anymore (meaning we're not on mainScene)
        assertThat(robot.lookup("#manageAccountButton").tryQuery().isEmpty());
    }
    */
}
