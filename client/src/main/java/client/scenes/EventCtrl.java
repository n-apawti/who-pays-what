package client.scenes;

import client.MyFXML;
import client.MyModule;
import com.google.inject.Injector;
import commons.Event;
import commons.Participant;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.util.List;

import static com.google.inject.Guice.createInjector;

public class EventCtrl  implements EventSetter{
    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);
    @FXML
    private Button backButton;
    @FXML
    private ComboBox<String> participantComboBox;
    @FXML
    private ComboBox<String> participantComboBox2;
    @FXML
    private ListView<String> participantListView;
    private String eventName;
    private Event event;
    private String eventCode;
    private List<Participant> participants;

    // Method to initialize the controller

    public void initializee() {
        // Retrieve participant names from the database
        this.participants = event.getParticipants();


        ObservableList<String> participantNames = FXCollections.observableArrayList();

        for(Participant participant : participants){
            participantNames.add(participant.getName());
        }
        // Populate the ListView with participant names
        participantComboBox.setItems(participantNames);
        participantComboBox2.setItems(participantNames);
        participantComboBox.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                // newValue contains the newly selected participant name
                updateCertainThings(newValue);
            }
        });
    }
    private void updateCertainThings(String participantName) {

        ObservableList<String> certainThings = FXCollections.observableArrayList();
        if ("Participant 1".equals(participantName)) {
            certainThings.addAll("Thing A", "Thing B", "Thing C");
        } else if ("Participant 2".equals(participantName)) {
            certainThings.addAll("Thing X", "Thing Y", "Thing Z");
        }

        participantListView.setItems(certainThings);

    }
    @Override
    public void setEvent(Event updatedEvent) {
        this.event = updatedEvent;
    }
    @Override
    public void setEventName(String selectedEvent) {
        System.out.println(selectedEvent);
        this.eventName = selectedEvent;
    }
    @Override
    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
        System.out.println(eventCode);
    }

    @FXML
    private void handleBackToStartScreen() {
        handleButton("StartScreen.fxml", "Start Screen", StartScreenCtrl.class);
    }

    @FXML
    private void handleInvitation() {
        handleButton("Invite.fxml", "Invitation", InviteCtrl.class);
    }

    @FXML
    private void handleAddParticipant() {
        handleButton("ContactDetails.fxml", "Add Participant", ContactDetailsCtrl.class);
    }

    @FXML
    private void handleAddExpense() {
        Stage stage = (Stage) backButton.getScene().getWindow();

        try {
            // Load the StartScreen page FXML file
            var addExpensePageRoot = FXML.load(AddExpenseCtrl.class, "client", "scenes", "AddExpense.fxml");

            // Get the controller instance from the loaded FXML file
            AddExpenseCtrl controller = (AddExpenseCtrl) addExpensePageRoot.getKey();

            // Pass the user input to the DetailOverview controller
            controller.setEventCode(event.getInviteCode());
            controller.setEventName(event.getEventName());
            controller.setEvent(event);
            controller.initializeExpense();


            // Create a new scene with the loaded root node
            var screenScene = new Scene(addExpensePageRoot.getValue());
            screenScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());

            // Set the new scene to the stage
            stage.setScene(screenScene);

            // Optionally, set the title of the stage
            stage.setTitle("Add Expense");

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleOpenDebts() {
        handleButton("OpenDebts.fxml", "Open Debts", OpenDebtsCtrl.class);
    }

    private void handleButton(String file, String title, Class<? extends EventSetter> className) {
        // Close the current window and return to the StartScreen
        Stage stage = (Stage) backButton.getScene().getWindow();

        try {
            // Load the StartScreen page FXML file
            var screenRoot = FXML.load(className, "client", "scenes", file);

            // Get the controller instance from the loaded FXML file
            EventSetter controller = screenRoot.getKey();

            // Pass the user input to the DetailOverview controller
            controller.setEventCode(event.getInviteCode());
            controller.setEventName(event.getEventName());
            controller.setEvent(event);


            // Create a new scene with the loaded root node
            var screenScene = new Scene(screenRoot.getValue());
            screenScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());

            // Set the new scene to the stage
            stage.setScene(screenScene);

            // Optionally, set the title of the stage
            stage.setTitle(title);

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}