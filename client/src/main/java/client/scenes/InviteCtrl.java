package client.scenes;

import client.MyFXML;
import client.MyModule;
import client.scenes.EventCtrl;
import com.google.inject.Injector;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import static com.google.inject.Guice.createInjector;

public class InviteCtrl {
    private static final Injector INJECTOR = createInjector(new MyModule());
    private static MyFXML FXML = new MyFXML(INJECTOR);
    @FXML
    private Button backButton;
    private String event;

    @FXML
    private void handleBackToEventPage() {

        // Get the current stage
        Stage stage = (Stage) backButton.getScene().getWindow();

        try {
            // Load the Event page FXML file
            var eventPageRoot = FXML.load(EventCtrl.class, "client", "scenes", "Event.fxml");

            // Get the controller instance of the Event page
            EventCtrl eventPageController = (EventCtrl) eventPageRoot.getKey();

            // Pass information about the selected event to the Event page controller
            eventPageController.setSelectedEvent(event);

            // Create a new scene with the loaded root node
            var eventPageScene = new Scene(eventPageRoot.getValue());
            eventPageScene.getStylesheets().add(InviteCtrl.class.getResource("AppStyleSheet.css").toExternalForm());


            // Set the new scene to the stage
            stage.setScene(eventPageScene);

            // Optionally, set the title of the stage
            stage.setTitle(event);

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void initialize(String event) {
        this.event = event;
        System.out.println(event);
    }
}
