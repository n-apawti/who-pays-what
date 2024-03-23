package client.scenes;

import client.MyFXML;
import client.MyModule;
import com.google.inject.Injector;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import org.apache.commons.lang3.RandomStringUtils;

import static com.google.inject.Guice.createInjector;

public class AdminPasswordCtrl {

    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);

    @FXML
    private Button ok;
    @FXML
    private Button backButton;
    @FXML
    private TextField password;
    @FXML
    private Label passwordEmptyWarning;
    @FXML
    private Label passwordWrongWarning;
    private String passwordCode;

    /**
     * Method to initialize the controller
     */
    @FXML
    public void initialize() {
        passwordEmptyWarning.setVisible(false);
        passwordWrongWarning.setVisible(false);

        passwordCode = RandomStringUtils.randomAlphanumeric(8);
        System.out.println(passwordCode);
        password.setOnKeyPressed(event -> {
            if (event.getCode().equals(KeyCode.ENTER)) {
                handleAdmin(null);
            }
        });
    }


    /**
     * action to go back to startScreen
     */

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


    /**
     * action to go to admin page
     *
     * @param event
     */
    @FXML
    private void handleAdmin(ActionEvent event) {
        // Navigate to the page of the event
        if (password.getText().isEmpty()) {
            passwordEmptyWarning.setVisible(true);
            passwordWrongWarning.setVisible(false);
        } else {
            passwordEmptyWarning.setVisible(false);
            if (passwordCode.equals(password.getText())) {
                navigateToAdminPage();
            } else {
                passwordWrongWarning.setVisible(true);
            }
        }

    }

    /**
     * Method to navigate to the admin page
     */
    private void navigateToAdminPage() {

        Stage stage = (Stage) ok.getScene().getWindow();
        try {
            var adminRoot = FXML.load(AdminCtrl.class, "client", "scenes", "Admin.fxml");
            var adminScene = new Scene(adminRoot.getValue());
            adminScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());
            stage.setScene(adminScene);
            stage.setTitle("Admin");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
