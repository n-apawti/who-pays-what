package client.scenes;

import client.MyFXML;
import client.MyModule;
import com.google.inject.Injector;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

import static com.google.inject.Guice.createInjector;

public class StartScreenCtrl {

    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);
    @FXML
    private TextField createTextField;
    @FXML
    private TextField joinTextField;
    @FXML
    private ListView<String> recentEventsListView;

    @FXML
    private Button admin;




    @FXML
    private void initialize() {
        // Retrieve list of recent events from the database
//        List<Event> recentEvents = retrieveRecentEventsFromDatabase();
        List<String> recentEvents = new ArrayList<>(){{
            add("Heelo");
            add("Buee");
            add("Psikee");
            add("Heelo");
            add("Buee");
            add("Psikee");
            add("Heelo");
            add("Buee");
            add("Psikee");
        }};

        // Populate the ListView with the recent events
        recentEventsListView.getItems().addAll(recentEvents);
    }

    private List<String> retrieveRecentEventsFromDatabase() {
        // Query your database and retrieve the list of recent events
        // Return the list of recent events
        return null;
    }

    @FXML
    private void handleEventSelection(MouseEvent event) {
        // Check if an event was double-clicked
        if (event.getClickCount() == 1) {
            // Retrieve the selected event from the ListView
            String selectedEvent = recentEventsListView.getSelectionModel().getSelectedItem();

            // Navigate to the Event page, passing information about the selected event
            navigateToEventPage(selectedEvent);
        }
    }

    private void navigateToEventPage(String selectedEvent) {
        try {
            // Load the Event page FXML file
            var eventPageRoot = FXML.load(EventCtrl.class, "client", "scenes", "Event.fxml");

            // Get the controller instance of the Event page
            EventCtrl eventPageController = (EventCtrl) eventPageRoot.getKey();

            // Pass information about the selected event to the Event page controller
            eventPageController.setSelectedEvent(selectedEvent);

            // Create a new scene with the loaded root node
            var eventPageScene = new Scene(eventPageRoot.getValue());
            eventPageScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());


            // Get the stage from the current scene
            var stage = (Stage) recentEventsListView.getScene().getWindow();

            // Set the new scene to the stage
            stage.setScene(eventPageScene);

            // Optionally, set the title of the stage
            stage.setTitle(selectedEvent);

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

@FXML
private void handleCreateClick(ActionEvent event) {
    // Navigate to the page of the event

    navigateCreateToContactDetailPage();
}

private void navigateCreateToContactDetailPage() {
    try {
        String userInput = createTextField.getText();

        // Load the Event.fxml file
        var contactDetailsRoot = FXML.load(ContactDetailsCtrl.class, "client", "scenes", "ContactDetails.fxml");

        // Get the controller instance from the loaded FXML file
        ContactDetailsCtrl controller = (ContactDetailsCtrl) contactDetailsRoot.getKey();

        // Pass the user input to the DetailOverview controller
        controller.setEventName(userInput);

        // Create a new scene with the loaded root node
        var contactScene = new Scene(contactDetailsRoot.getValue());
        contactScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());


        // Get the stage from the current scene
        var stage = (Stage) createTextField.getScene().getWindow();



        // Set the new scene to the stage
        stage.setScene(contactScene);

        // Optionally, set the title of the stage
        stage.setTitle("Contact Details"); // You can set the event name as the title

        // Show the stage
        stage.show();
    } catch (Exception e) {
        e.printStackTrace();
    }
}

@FXML
private void handleJoinClick(ActionEvent event) {
    // Navigate to the page of the event

    navigateJoinToContactDetailPage();
}

private void navigateJoinToContactDetailPage() {
    try {
        String userInput = joinTextField.getText();

        // Load the Event.fxml file
        var contactDetailsRoot = FXML.load(ContactDetailsCtrl.class, "client", "scenes", "ContactDetails.fxml");

        // Get the controller instance from the loaded FXML file
        ContactDetailsCtrl controller = (ContactDetailsCtrl) contactDetailsRoot.getKey();

        // Pass the user input to the DetailOverview controller
        controller.setEventCode(userInput);


        // Create a new scene with the loaded root node
        var contactScene = new Scene(contactDetailsRoot.getValue());
        contactScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());


        // Get the stage from the current scene
        var stage = (Stage) createTextField.getScene().getWindow();

        // Set the new scene to the stage
        stage.setScene(contactScene);

        // Optionally, set the title of the stage
        stage.setTitle("Contact Details"); // You can set the event name as the title

        // Show the stage
        stage.show();
    } catch (Exception e) {
        e.printStackTrace();
    }
}

@FXML
private void handleAdmin(ActionEvent event) {
    // Navigate to the page of the event

    navigateToAdminPasswordPage();
}

private void navigateToAdminPasswordPage(){
    Stage stage = (Stage) admin.getScene().getWindow();
    try {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/scenes/AdminPasswordPage.fxml"));
        //loader.setControllerFactory(param -> new AdminCtrl(ServerUtils server)); // Provide arguments to the constructor
        Parent adminRoot = loader.load();
        var adminScene = new Scene(adminRoot);
        stage.setScene(adminScene);
        stage.show();
    } catch (Exception e) {
        e.printStackTrace();
    }
}
}
