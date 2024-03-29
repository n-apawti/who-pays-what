package client.scenes;

import client.MyFXML;
import client.MyModule;
import client.utils.ServerUtils;
import com.google.inject.Inject;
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

import java.util.ResourceBundle;

import static com.google.inject.Guice.createInjector;

public class AdminPasswordCtrl {

    @Inject
    public AdminPasswordCtrl(ServerUtils server, MainCtrl mainCtrl) {
        this.server = server;
        this.mainCtrl = mainCtrl;
    }

    private final ServerUtils server;
    private final MainCtrl mainCtrl;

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
    ResourceBundle bundle = ResourceBundle.getBundle("bundles.language");

    public void updateLanguage(ResourceBundle rb){
        bundle = rb;
        password.setPromptText(bundle.getString("password"));
        passwordEmptyWarning.setText(bundle.getString("passwordEmptyWarning"));
        passwordWrongWarning.setText(bundle.getString("passwordWrongWarning"));
        ok.setText(bundle.getString("okButton"));
        backButton.setText(bundle.getString("backButton"));
    }

    /**
     * Method to initialize the controller
     */
    @FXML
    public void refresh(){
        passwordCode =  RandomStringUtils.randomAlphanumeric(8);
        System.out.println(passwordCode);
        password.setOnKeyPressed(event -> {
            if (event.getCode().equals(KeyCode.ENTER)) {
                handleAdmin(null);
            }});
        password.setText("");
        passwordEmptyWarning.setVisible(false);
        passwordWrongWarning.setVisible(false);
    }


    /**
     * action to go back to startScreen
     */

    @FXML
    private void handleBackToStartScreen() {
        mainCtrl.showStartScreen();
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
    private void navigateToAdminPage(){
        mainCtrl.showAdminScreen();
    }
}
