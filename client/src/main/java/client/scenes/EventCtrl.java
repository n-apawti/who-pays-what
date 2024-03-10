package client.scenes;

import client.MyFXML;
import client.MyModule;
import com.google.inject.Injector;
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

import static com.google.inject.Guice.createInjector;

public class EventCtrl {
    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);
    @FXML
    private Button backButton;
    @FXML
    private ComboBox<String> participantComboBox;
    @FXML
    private ListView participantListView;
    private String event;

    // Method to initialize the controller
    @FXML
    public void initialize() {
        // Retrieve participant names from the database
        ObservableList<String> participantNames = FXCollections.observableArrayList();
        participantNames.addAll("Participant 1", "Participant 2", "Participant 3"); // Replace with actual participant names

        // Populate the ListView with participant names
        participantComboBox.setItems(participantNames);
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

    public void setSelectedEvent(String selectedEvent) {
        System.out.println(selectedEvent);
        this.event = selectedEvent;
    }

    @FXML
    private void handleBackToStartScreen() {
        handleButton("StartScreen.fxml", "Start Screen");
    }

    @FXML
    private void handleInvitation() {
        handleButton("Invite.fxml", "Invitation");
    }

    @FXML
    private void handleAddParticipant() {
        handleButton("ContactDetails.fxml", "Add Participant");
    }

    @FXML
    private void handleAddExpense() {
        handleButton("AddExpense.fxml", "Add Expense");
    }

    @FXML
    private void handleOpenDebts() {
        handleButton("OpenDebts.fxml", "Open Debts");
    }

    private void handleButton(String file, String title) {
        // Close the current window and return to the StartScreen
        Stage stage = (Stage) backButton.getScene().getWindow();

        try {
            // Load the StartScreen page FXML file
            var screenRoot = FXML.load(OpenDebtsCtrl.class, "client", "scenes", file);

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