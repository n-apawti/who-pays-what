package client.scenes;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;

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

    /**
     * Method to initialize the controller
     */
    @FXML
    public void refresh(){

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
            if (server.getPassword().equals(password.getText())) {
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
