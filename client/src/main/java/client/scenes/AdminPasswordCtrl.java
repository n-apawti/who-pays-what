package client.scenes;

import client.MyFXML;
import client.MyModule;
import client.utils.GuiceControllerFactory;
import com.google.inject.Injector;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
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

    private String passwordCode;

    @FXML
    public void initialize() {
        passwordCode =  RandomStringUtils.randomAlphanumeric(8);
        System.out.println(passwordCode);
        password.setOnKeyPressed(event -> {
                    if (event.getCode().equals(KeyCode.ENTER)) {
                      handleAdmin(null);
                    }});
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




    @FXML
    private void handleAdmin(ActionEvent event) {
        // Navigate to the page of the event
        if(password.getText() != null && passwordCode.equals(password.getText())){
            navigateToAdminPage();
        } else{
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Wrong password");
            alert.setContentText("please fill in the correct password!");
            alert.showAndWait();
        }

    }

    private void navigateToAdminPage(){

        Stage stage = (Stage) ok.getScene().getWindow();
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/scenes/Admin.fxml"));

            loader.setControllerFactory(new GuiceControllerFactory(INJECTOR)); // this is necessary to inject the serverUtils without constructor
            Parent adminRoot = loader.load();
            var adminScene = new Scene(adminRoot);
            stage.setScene(adminScene);
            stage.setTitle("Admin");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
