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
        // Close the current window and return to the StartScreen
        Stage stage = (Stage) backButton.getScene().getWindow();

        try {
            // Load the StartScreen page FXML file
            var startScreenRoot = FXML.load(StartScreenCtrl.class, "client", "scenes", "StartScreen.fxml");

            // Create a new scene with the loaded root node
            var startScreenScene = new Scene(startScreenRoot.getValue());
            startScreenScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());

            // Set the new scene to the stage
            stage.setScene(startScreenScene);

            // Optionally, set the title of the stage
            stage.setTitle("Start Screen");

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleInvitation() {
        // Close the current window and return to the StartScreen
        Stage stage = (Stage) backButton.getScene().getWindow();

        try {
            // Load the StartScreen page FXML file
            var inviteScreenRoot = FXML.load(InviteCtrl.class, "client", "scenes", "Invite.fxml");

            // Get the controller instance from the loaded FXML file
            InviteCtrl controller = (InviteCtrl) inviteScreenRoot.getKey();
            // Pass the user input to the DetailOverview controller
            controller.initialize(event);

            // Create a new scene with the loaded root node
            var inviteScreenScene = new Scene(inviteScreenRoot.getValue());
            inviteScreenScene.getStylesheets().add(InviteCtrl.class.getResource("AppStyleSheet.css").toExternalForm());

            // Set the new scene to the stage
            stage.setScene(inviteScreenScene);

            // Optionally, set the title of the stage
            stage.setTitle("Invitation");

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAddParticipant() {
        // Close the current window and return to the StartScreen
        Stage stage = (Stage) backButton.getScene().getWindow();

        try {
            // Load the StartScreen page FXML file
            var contactDetailRoot = FXML.load(ContactDetailsCtrl.class, "client", "scenes", "ContactDetails.fxml");

            // Get the controller instance from the loaded FXML file
            ContactDetailsCtrl controller = (ContactDetailsCtrl) contactDetailRoot.getKey();
            // Pass the user input to the DetailOverview controller
            controller.setEventName(event);

            // Create a new scene with the loaded root node
            var contactDetailScene = new Scene(contactDetailRoot.getValue());
            contactDetailScene.getStylesheets().add(ContactDetailsCtrl.class.getResource("AppStyleSheet.css").toExternalForm());
            // Set the new scene to the stage
            stage.setScene(contactDetailScene);

            // Optionally, set the title of the stage
            stage.setTitle("Add Participant");

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

        @FXML
        private void handleAddExpense() {
            // Close the current window and return to the StartScreen
            Stage stage = (Stage) backButton.getScene().getWindow();

            try {
                // Load the StartScreen page FXML file
                var expenseScreenRoot = FXML.load(AddExpenseCtrl.class, "client", "scenes", "AddExpense.fxml");

                // Create a new scene with the loaded root node
                var expenseScreenScene = new Scene(expenseScreenRoot.getValue());
                expenseScreenScene.getStylesheets().add(AddExpenseCtrl.class.getResource("AppStyleSheet.css").toExternalForm());

                // Set the new scene to the stage
                stage.setScene(expenseScreenScene);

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
        // Close the current window and return to the StartScreen
        Stage stage = (Stage) backButton.getScene().getWindow();

        try {
            // Load the StartScreen page FXML file
            var debtScreenRoot = FXML.load(OpenDebtsCtrl.class, "client", "scenes", "OpenDebts.fxml");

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
