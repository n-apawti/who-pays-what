package client.scenes;

import client.MyFXML;
import client.MyModule;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import com.google.inject.Injector;
import commons.Event;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

import static com.google.inject.Guice.createInjector;

public class StartScreenCtrl implements EventSetter{

    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);
    @FXML
    private TextField createTextField;
    @FXML
    private TextField joinTextField;
    @FXML
    private Label createWarning;
    @FXML
    private Label joinWarning;
    @FXML
    private ListView<String> recentEventsListView;
    private List<Event> recentEventsList = new ArrayList<>();
    @FXML
    private Button admin;
    @FXML
    private Button settings;

    @Inject
    ServerUtils server;



    @FXML
    private void initialize() {
        // Retrieve list of recent events from the database
//        List<Event> recentEvents = retrieveRecentEventsFromDatabase();

        List<String> recentEvents = new ArrayList<>();

        createWarning.setVisible(false);
        joinWarning.setVisible(false);
        // Populate the ListView with the recent events
        recentEventsList.addAll(server.getEvents());
        for(Event event : recentEventsList){
            recentEvents.add(event.getEventName());
        }
        recentEventsListView.getItems().addAll(recentEvents);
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
            eventPageController.setEvent(recentEventsList.get(recentEventsListView.getSelectionModel().getSelectedIndex()));
            eventPageController.initializee();
            eventPageController.setEventName(selectedEvent);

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

        if (createTextField.getText().isEmpty()) {
            // If it's empty, show the prompt label
            createWarning.setVisible(true);
        } else {
            // If not empty, navigate to the contact detail page
            navigateCreateToContactDetailPage();
        }
    }

    private void navigateCreateToContactDetailPage() {
        try {
            String userInput = createTextField.getText();
            Event userEvent = new Event(userInput);
            //ServerUtils.addEvent(userEvent);

            // Load the Event.fxml file
            var contactDetailsRoot = FXML.load(ContactDetailsCtrl.class, "client", "scenes", "ContactDetails.fxml");

            // Get the controller instance from the loaded FXML file
            ContactDetailsCtrl controller = (ContactDetailsCtrl) contactDetailsRoot.getKey();

            // Pass the user input to the DetailOverview controller
            //controller.setEventName(userInput);
            controller.setEventCode(userEvent.getInviteCode());
            controller.setEventName(userEvent.getEventName());
            controller.setEvent(userEvent);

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
        if (joinTextField.getText().isEmpty()) {
            // If it's empty, show the prompt label
            joinWarning.setVisible(true);
        } else {
            navigateJoinToContactDetailPage();
        }
    }

    private void navigateJoinToContactDetailPage() {
        try {
            String userInput = joinTextField.getText();

            // Load the Event.fxml file
            var contactDetailsRoot = FXML.load(ContactDetailsCtrl.class, "client", "scenes", "ContactDetails.fxml");

            // Get the controller instance from the loaded FXML file
            ContactDetailsCtrl controller = (ContactDetailsCtrl) contactDetailsRoot.getKey();

            // Pass the user input to the DetailOverview controller
            String input = joinTextField.getText();
            Event userEvent = server.getEvent(input);
            controller.setEventCode(userEvent.getInviteCode());
            controller.setEventName(userEvent.getEventName());
            controller.setEvent(userEvent);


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

    /**
     * action to go to admin page
     * @param event the event that is connected to the button
     */
    @FXML
    private void handleAdmin(ActionEvent event) {
        // Navigate to the page of the event

        navigateToAdminPasswordPage();
    }

    /**
     * a method to navigate to the admin password page
     */
    private void navigateToAdminPasswordPage(){
        Stage stage = (Stage) admin.getScene().getWindow();
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/scenes/AdminPasswordPage.fxml"));
            //loader.setControllerFactory(param -> new AdminCtrl(ServerUtils server)); // Provide arguments to the constructor
            Parent adminRoot = loader.load();
            var adminScene = new Scene(adminRoot);
            adminScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());
            stage.setScene(adminScene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSettings(ActionEvent event) {
        navigateToSettingsPage();
    }
    private void navigateToSettingsPage(){
        Stage stage = (Stage) settings.getScene().getWindow();
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/scenes/UserSettings.fxml"));
            //loader.setControllerFactory(param -> new AdminCtrl(ServerUtils server)); // Provide arguments to the constructor
            Parent settingsRoot = loader.load();
            var settingsScene = new Scene(settingsRoot);
            settingsScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());
            stage.setScene(settingsScene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Override
    public void setEvent(Event eventName) {
    }

    @Override
    public void setEventCode(String eventCode) {
    }

    @Override
    public void setEventName(String eventName) {
    }

}
