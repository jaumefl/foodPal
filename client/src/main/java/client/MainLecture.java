package client ;
import java.net.URL ;

import com.google.inject.Guice;
import com.google.inject.Injector;
import javafx.application.Application ;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene ;
import javafx.scene.control.Label;
import javafx.stage.Stage ;
public class MainLecture extends Application {
    private static final Injector INJECTOR = Guice.createInjector( new MyModule ());
    private static final MyFXML FXML = new MyFXML(INJECTOR);
    public static void main ( String [] args ) {
        launch (args);
    }
    @Override
    public void start ( Stage primaryStage ) throws Exception {
        var red = FXML.load(RedCtrl.class, "client" , "red.fxml" );
        var blue = FXML.load(BlueCtrl.class,"client" , "blue.fxml" );
        var pc = INJECTOR.getInstance( PrimaryCtrl.class );
        System.out.println("PRIMARY STAGE = " + primaryStage);
        pc.init(primaryStage, red, blue);
    }
    private static URL getLocation ( String path ) {
        return MainLecture.class.getClassLoader().getResource(path);
    }
    @FXML
    public Label myLabel ;
    private int numClicks = 0;
    public void click() {
        System.out.println( " You clicked the Button ! " );
        myLabel.setText(" # clicks : " + numClicks ++);
    }
}
