package client.scenes;

import client.MyFXML;
import client.MyModule;
import com.google.inject.Injector;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;

import static com.google.inject.Guice.createInjector;

public class EventCtrl {
    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);
    @FXML
    private Button backButton;
    @FXML
    private ComboBox<String> participantComboBox;
    private String event;

    // Method to initialize the controller
    @FXML
    public void initialize() {
        // Retrieve participant names from the database
        ObservableList<String> participantNames = FXCollections.observableArrayList();
        participantNames.addAll("Participant 1", "Participant 2", "Participant 3"); // Replace with actual participant names

        // Populate the ListView with participant names
        participantComboBox.setItems(participantNames);
    }
    public void setSelectedEvent(String selectedEvent) {
        System.out.println(selectedEvent);
        this.event = selectedEvent;
    }

    @FXML
    private void handleBackToStartScreen() {
        handleButton("StartScreen.fxml");
    }

    @FXML
    private void handleInvitation() {
        handleButton("Invite.fxml");
    }

    @FXML
    private void handleAddParticipant() {
        handleButton("ContactDetails.fxml");
    }

        @FXML
        private void handleAddExpense() {
            handleButton("AddExpense.fxml");
        }

    @FXML
    private void handleOpenDebts() {
        handleButton("OpenDebts.fxml");
    }

    private void handleButton(String file) {
        // Close the current window and return to the StartScreen
        Stage stage = (Stage) backButton.getScene().getWindow();

        try {
            // Load the StartScreen page FXML file
            var debtScreenRoot = FXML.load(OpenDebtsCtrl.class, "client", "scenes", file);

            // Create a new scene with the loaded root node
            var debtScreenScene = new Scene(debtScreenRoot.getValue());
            debtScreenScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());

            // Set the new scene to the stage
            stage.setScene(debtScreenScene);

            // Optionally, set the title of the stage
            stage.setTitle("Open Debts");

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}