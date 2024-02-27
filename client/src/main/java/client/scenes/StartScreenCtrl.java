package client.scenes;

import client.MyFXML;
import client.MyModule;
import com.google.inject.Injector;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import static com.google.inject.Guice.createInjector;

public class StartScreenCtrl {

    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);
    @FXML
    private TextField eventTextField;

    @FXML
    private void handleEventClick(ActionEvent event) {
        // Get the name of the event from the text field
        String eventName = "Event.fxml";

        // Navigate to the page of the event
        navigateToEventPage(eventName);
    }

    private void navigateToEventPage(String eventName) {
        try {
            // Load the Event.fxml file
            var event1Root = FXML.load(EventCtrl.class, "client", "scenes", "Event.fxml");

            // Create a new scene with the loaded root node
            var event1Scene = new Scene(event1Root.getValue());

            // Get the stage from the current scene
            var stage = (Stage) eventTextField.getScene().getWindow();

            // Set the new scene to the stage
            stage.setScene(event1Scene);

            // Optionally, set the title of the stage
            stage.setTitle(eventName); // You can set the event name as the title

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
