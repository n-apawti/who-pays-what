package client.scenes;

import client.MyFXML;
import client.MyModule;
import com.google.inject.Injector;
import commons.Event;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.awt.*;

import static com.google.inject.Guice.createInjector;

public class OpenDebtsCtrl implements EventSetter {
    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);
    private Event event;
    private String eventCode;
    private String eventName;

    @FXML
    private Button cancelButton;

    @FXML
    void handleBackToEventPageDebts() {
        // Close the current window and return to the StartScreen
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        try {
            // Load the StartScreen page FXML file
            var screenRoot = FXML.load(EventCtrl.class, "client", "scenes", "Event.fxml");

            EventCtrl eventPageController = (EventCtrl) screenRoot.getKey();

            // Pass information about the selected event to the Event page controller
            eventPageController.setEventName(eventName);
            eventPageController.setEvent(event);
            eventPageController.setEventCode(eventCode);
            eventPageController.initializee();

            // Create a new scene with the loaded root node
            var screenScene = new Scene(screenRoot.getValue());
            screenScene.getStylesheets().add(EventCtrl.class.getResource("AppStyleSheet.css").toExternalForm());

            // Set the new scene to the stage
            stage.setScene(screenScene);

            // Optionally, set the title of the stage
            stage.setTitle(eventName);

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @Override
    public void setEvent(Event event) {
        this.event = event;
    }

    @Override
    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
    }

    @Override
    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    @FXML
    private ListView<?> list;

    @FXML
    public void initialize() {

    }
}
