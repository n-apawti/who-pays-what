package client.scenes;

import client.MyFXML;
import client.MyModule;
import com.google.inject.Injector;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import static com.google.inject.Guice.createInjector;

public class EventCtrl {
    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);
    @FXML
    private Button backButton;
    @FXML
    private Button addExpenseButton;
    public void setSelectedEvent(String selectedEvent) {
        System.out.println(selectedEvent);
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
    public void handleAddExpense() {
        try {
            var addExpenseRoot = FXML.load(AddExpenseCtrl.class, "client", "scenes", "AddExpense.fxml");

            AddExpenseCtrl controller = (AddExpenseCtrl) addExpenseRoot.getKey();

            var addExpenseScene = new Scene(addExpenseRoot.getValue());
            addExpenseScene.getStylesheets().add(AddExpenseCtrl.class.getResource("AppStyleSheet.css").toExternalForm());

            var stage = (Stage) addExpenseButton.getScene().getWindow();

            stage.setScene(addExpenseScene);

            stage.setTitle("AddExpense");

            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}