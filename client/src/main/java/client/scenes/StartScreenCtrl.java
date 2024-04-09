package client.scenes;

import client.MyFXML;
import client.MyModule;
import client.utils.ServerConfig;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import com.google.inject.Injector;
import commons.Event;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.ResourceBundle;

import static client.scenes.MainCtrl.*;

public class StartScreenCtrl {
    @FXML
    public Button testCredentials;

    @Inject
    public StartScreenCtrl(ServerUtils server, MainCtrl mainCtrl, ServerConfig config) {
        this.server = server;
        this.mainCtrl = mainCtrl;
        this.config = config;
    }

    @FXML
    public Label validCredentials;
    @FXML
    public Label invalidCredentials;
    private final ServerUtils server;
    private ServerConfig config;
    private final MainCtrl mainCtrl;

    @FXML
    TextField createTextField;
    @FXML
    TextField joinTextField;
    @FXML
    Label createWarning;
    @FXML
    Label joinEmptyWarning;
    @FXML
    Label joinInvalidWarning;
    @FXML
    ListView<String> recentEventsListView;
    private List<Event> recentEventsList = new ArrayList<>();
    @FXML
    Button admin;
    @FXML
    Button settings;
    @FXML
    Button createButton;
    @FXML
    Button joinButton;
    private ResourceBundle bundle = ResourceBundle.getBundle("bundles.language");

    @FXML
    public void initialize() {
        // Retrieve list of recent events from the database
//        List<Event> recentEvents = retrieveRecentEventsFromDatabase();


        intializeExtracted(createWarning,createTextField,joinEmptyWarning,joinInvalidWarning,recentEventsListView, joinTextField, validCredentials, invalidCredentials);
    }

        List<String> recentEvents = new ArrayList<>();


    void intializeExtracted(Label createWarning, TextField createTextField, Label joinEmptyWarning, Label joinInvalidWarning, ListView<String> recentEventsListView, TextField joinTextField, Label validCredentials, Label invalidCredentials) {
        // the recent events are not user specific, so we need to improve this
        List<String> recentEvents = new ArrayList<>();
        recentEventsList.addAll(getRecentEvents());
        for (Event event : recentEventsList) {
            if (event != null) recentEvents.add(event.getEventName());
        }
        recentEventsListView.getItems().addAll(recentEvents);

        createTextField.setOnKeyPressed(event -> {
            if (event.getCode().equals(KeyCode.ENTER)) {
                handleCreateClick(null);
            }
        });

        joinTextField.setOnKeyPressed(event -> {
            if (event.getCode().equals(KeyCode.ENTER)) {
                handleJoinClick(null);
            }
        });

        invalidCredentials.setVisible(false);
        validCredentials.setVisible(false);

        recentEventsListView.setOnKeyPressed(event -> {
            if (event.getCode().equals(KeyCode.ENTER)) {
                try {
                    // Navigate to the Event page, passing information about the selected event
                    String invitecode = recentEventsList.get(recentEventsListView.getSelectionModel().getSelectedIndex()).getInviteCode();
                    mainCtrl.setEventCode(invitecode);
                    mainCtrl.showEventScreen();
                } catch (Exception e) {
                }
            }
        });
    }

    public List<Event> getRecentEvents() {
        List<Event> events = new ArrayList<>();
        for (int i = 1; i < 7; i++) {
            String eventCode = readConfigValue("EventCode" + i);
            if (eventCode == "null") {
                break;
            }
            Event event = server.getEvent(eventCode);
            events.add(event);
        }
        return events;
    }


    public void updateLanguage(ResourceBundle rb){
        updateLanguageLogic(createButton, joinButton, admin, settings, createTextField, joinTextField, createWarning, joinEmptyWarning, joinInvalidWarning, rb, validCredentials, invalidCredentials, testCredentials);
        refresh();
    }

    public void updateLanguageLogic(Button createButton, Button joinButton, Button admin, Button settings, TextField createTextField, TextField joinTextField, Label createWarning, Label joinEmptyWarning, Label joinInvalidWarning, ResourceBundle rb, Label validCredentials, Label invalidCredentials, Button testCredentials) {
        bundle = rb;
        createButton.setText(bundle.getString("createButton"));
        joinButton.setText(bundle.getString("joinButton"));
        admin.setText(bundle.getString("adminButton"));
        settings.setText(bundle.getString("settingsButton"));
        createTextField.setPromptText(bundle.getString("createTextField"));
        joinTextField.setPromptText(bundle.getString("joinTextField"));
        createWarning.setText(bundle.getString("createWarning"));
        joinEmptyWarning.setText(bundle.getString("joinEmptyWarning"));
        joinInvalidWarning.setText(bundle.getString("joinInvalidWarning"));
        invalidCredentials.setText(bundle.getString("invalidCredentials"));
        validCredentials.setText(bundle.getString("validCredentials"));
        testCredentials.setText(bundle.getString("testCredentials"));
        refresh();
    }

    public void refresh() {
        refreshLogic(recentEventsList, recentEventsListView, createTextField, joinTextField, createWarning, joinEmptyWarning, joinInvalidWarning, getRecentEvents(), validCredentials, invalidCredentials);
    }

    void refreshLogic(List<Event> recentEventsList, ListView<String> recentEventsListView, TextField createTextField, TextField joinTextField, Label createWarning, Label joinEmptyWarning, Label joinInvalidWarning, List<Event> recentEventsNew, Label validCredentials, Label invalidCredentials) {
        recentEventsList.clear();
        recentEventsListView.getItems().clear();
        List<String> recentEvents = new ArrayList<>();
        recentEventsList.addAll(recentEventsNew);
        for (Event event : recentEventsList) {
            if (event != null) recentEvents.add(event.getEventName());
        }
        recentEventsListView.getItems().addAll(recentEvents);
        createTextField.setText("");
        joinTextField.setText("");

        createWarning.setVisible(false);
        joinEmptyWarning.setVisible(false);
        joinInvalidWarning.setVisible(false);
        validCredentials.setVisible(false);
        invalidCredentials.setVisible(false);


        createTextField.getScene().addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.isControlDown() && event.getCode() == KeyCode.R) {
                // Perform the copy operation here (e.g., textField.copy())
                createTextField.requestFocus();
                event.consume(); // Consume the event to prevent further handling
            }
        });
        joinTextField.getScene().addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.isControlDown() && event.getCode() == KeyCode.J) {

                joinTextField.requestFocus();
                event.consume(); // Consume the event to prevent further handling
            }
        });
    }

    @FXML
    void handleEventSelection(MouseEvent event) {
        // Check if an event was double-clicked
        handleEventSelectionLogic(event, recentEventsListView, recentEventsList);
    }

    void handleEventSelectionLogic(MouseEvent event, ListView<String> recentEventsListView, List<Event> recentEventsList) {
        try {
            if (event.getClickCount() == 1) {
                // Retrieve the selected event from the ListView
                String selectedEvent = recentEventsListView.getSelectionModel().getSelectedItem();

                // Navigate to the Event page, passing information about the selected event
                String inviteCode = recentEventsList.get(recentEventsListView.getSelectionModel().getSelectedIndex()).getInviteCode();
                mainCtrl.setEventCode(inviteCode);
                mainCtrl.showEventScreen();
            }
        } catch (Exception e) {
        }
    }

    void navigateToEventPage(String selectedEvent) {
        mainCtrl.setEventCode(selectedEvent);
        mainCtrl.showEventScreen();
    }

    @FXML
    public void handleCreateClick(ActionEvent event) {
        // Navigate to the page of the event

        if (checkEmptyString(createTextField.getText())) {
            // If it's empty, show the prompt label
            createWarning.setVisible(true);
        } else {
            // If not empty, navigate to the contact detail page
            navigateCreateToContactDetailPage();
        }
    }

    public boolean checkEmptyString(String checkString){
        if(checkString == null || checkString.isEmpty()){
            return true;
        } else{
            return false;
        }
    }

    public void navigateCreateToContactDetailPage() {
        String userInput = createTextField.getText();

//        Event userEvent = new Event(userInput);
        ContactDetailsCtrl contactDetailsCtrl = mainCtrl.getContactDetailsCtrl();

        contactDetailsCtrl.setCreate(true);
        contactDetailsCtrl.setEventName(userInput);
//        mainCtrl.setEventCode(userEvent.getInviteCode());

        contactDetailsCtrl.refresh();
        mainCtrl.showContactDetailsScreen();
    }

    @FXML
    private void handleJoinClick(ActionEvent event) {
        // Navigate to the page of the event
        handleJoinClickLogic(joinTextField, joinInvalidWarning, joinEmptyWarning, recentEventsListView);
    }

    public void handleJoinClickLogic(TextField joinTextField, Label joinInvalidWarning, Label joinEmptyWarning, ListView<String> recentEventsListView) {
        if (joinTextField.getText().isEmpty()) {
            // If it's empty, show the prompt label
            joinInvalidWarning.setVisible(false);
            joinEmptyWarning.setVisible(true);
        } else {
            joinEmptyWarning.setVisible(false);
            navigateJoinToContactDetailPage(joinTextField, joinInvalidWarning, joinEmptyWarning, recentEventsListView);
        }
    }

    @FXML
    public void handleSettings(ActionEvent event) {
        mainCtrl.showSettingsScreen();
    }




    private void navigateJoinToContactDetailPage(TextField joinTextField, Label joinInvalidWarning, Label joinEmptyWarning, ListView<String> recentEventsListView) {
        String input = joinTextField.getText();
        Event userEvent = server.getEvent(input);

        if(userEvent == null){
            joinInvalidWarning.setVisible(true);
            return;
        }
        if (userEvent != null && !recentEventsListView.getItems().contains(userEvent.getEventName())) {
            writeConfigEvents(userEvent);
        }
         else{
            mainCtrl.setEventCode(input);
            mainCtrl.showEventScreen();
        }
    }

    /**
     * action to go to admin page
     *
     * @param event the event that is connected to the button
     */
    @FXML
    public void handleAdmin(ActionEvent event) {
        // Navigate to the page of the event
        mainCtrl.showAdminPasswordScreen();
//        navigateToAdminPasswordPage();
    }

    /**
     * a method to navigate to the admin password page
     */

    public void setEvent(Event eventName) {
    }

    public void setEventCode(String eventCode) {
    }

    public void setEventName(String eventName) {
    }

    public void handleETestCredentials(ActionEvent actionEvent) {
        if (mainCtrl.isValidEmailCredentials) {
            validCredentials.setVisible(true);
            invalidCredentials.setVisible(false);
        } else {
            validCredentials.setVisible(false);
            invalidCredentials.setVisible(true);
        }
    }

    public void setCreateWarning(Label createWarning) {
        this.createWarning = createWarning;
    }

    public void setCreateTextField(TextField createTextField) {
        this.createTextField = createTextField;
    }

}
