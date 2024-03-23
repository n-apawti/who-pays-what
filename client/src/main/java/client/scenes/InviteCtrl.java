package client.scenes;

import client.MyFXML;
import client.MyModule;
import com.google.inject.Injector;
import commons.Event;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import static com.google.inject.Guice.createInjector;

public class InviteCtrl implements EventSetter {
    @FXML
    private Label inviteLabel;


    private static final Injector INJECTOR = createInjector(new MyModule());
    private static MyFXML FXML = new MyFXML(INJECTOR);
    @FXML
    private Button backButton;
    private String eventName;
    private String eventCode;
    private Event event;
    @Override
    public void setEvent(Event event) {
        this.event = event;
    }

    @Override
    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
        inviteLabel.setText(eventCode);
    }

    @Override
    public void setEventName(String eventName) {
        this.eventName = eventName;
    }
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
            eventPageController.setEventName(eventName);
            eventPageController.setEventCode(eventCode);
            eventPageController.setEvent(event);
            eventPageController.initializee();

            // Create a new scene with the loaded root node
            var eventPageScene = new Scene(eventPageRoot.getValue());
            eventPageScene.getStylesheets().add(InviteCtrl.class.getResource("AppStyleSheet.css").toExternalForm());


            // Set the new scene to the stage
            stage.setScene(eventPageScene);

            // Optionally, set the title of the stage
            stage.setTitle(eventName);

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
