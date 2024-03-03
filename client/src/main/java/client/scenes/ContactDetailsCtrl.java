package client.scenes;

import client.MyFXML;
import client.MyModule;
import com.google.inject.Injector;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import static com.google.inject.Guice.createInjector;

public class ContactDetailsCtrl {
    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);
    @FXML
    private TextField nameTextField;
    @FXML
    private TextField emailTextField;
    @FXML
    private TextField ibanTextField;
    @FXML
    private TextField bicTextField;
    private String userInput;

    // Setter method for user input
    public void setEventName(String userInput) {
        this.userInput = userInput;
        // You can use this.userInput to access the user input in other methods of this controller
        System.out.println(userInput);
    }
    public void setEventCode(String userInput) {
        this.userInput = userInput;
        // You can use this.userInput to access the user input in other methods of this controller
        System.out.println(userInput);
    }

    @FXML
    private void handleOkButton() {
        // Retrieve contact details
        String name = nameTextField.getText();
        String email = emailTextField.getText();
        String iban = ibanTextField.getText();
        String bic = bicTextField.getText();

        // Check if any of the fields are empty
        if (name.isEmpty() || email.isEmpty() || iban.isEmpty() || bic.isEmpty()) {
            // Display an error message informing the user that all fields are required
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Empty Fields");
            alert.setContentText("All contact fields are required.");
            alert.showAndWait();
        } else {
            // All fields are filled, navigate to the Event page
            navigateToEventPage(userInput);
        }

        // Pass contact details to the Event page and add the person as a Participant
        // You need to implement this part based on your application's logic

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

            // Get the stage from the current scene
            var stage = (Stage) nameTextField.getScene().getWindow();
            eventPageScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());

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
    private void handleAbortButton() {
        // Close the current window and return to the StartPage
        System.out.println("aaa");
        navigateToStartPage();
    }

    private void navigateToStartPage() {
        try {
            // Load the Event page FXML file
            var startScreenRoot = FXML.load(StartScreenCtrl.class, "client", "scenes", "StartScreen.fxml");

            // Get the controller instance of the Event page
            StartScreenCtrl startScreenCtrl = (StartScreenCtrl) startScreenRoot.getKey();

            // Create a new scene with the loaded root node
            var startScreenScene = new Scene(startScreenRoot.getValue());
            startScreenScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());


            // Get the stage from the current scene
            var stage = (Stage) nameTextField.getScene().getWindow();

            // Set the new scene to the stage
            stage.setScene(startScreenScene);

            // Optionally, set the title of the stage
            stage.setTitle("Start Page");

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
