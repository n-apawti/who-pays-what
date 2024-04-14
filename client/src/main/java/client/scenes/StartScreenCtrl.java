package client.scenes;

import client.utils.ServerConfig;
import client.utils.ServerUtils;
import com.google.inject.Inject;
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

import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import static client.scenes.MainCtrl.*;

public class StartScreenCtrl {
    @FXML
    private Button testCredentials;

    /**
     * Injected constructor for StartScreenCtrl
     *
     * @param server
     * @param mainCtrl
     * @param config
     */
    @Inject
    public StartScreenCtrl(ServerUtils server, MainCtrl mainCtrl, ServerConfig config) {
        this.server = server;
        this.mainCtrl = mainCtrl;
        this.config = config;
    }

    @FXML
    private Label validCredentials;
    @FXML
    private Label invalidCredentials;
    private final ServerUtils server;
    private ServerConfig config;
    private final MainCtrl mainCtrl;

    @FXML
    private TextField createTextField;
    @FXML
    private TextField joinTextField;
    @FXML
    private Label createWarning;
    @FXML
    private Label joinEmptyWarning;
    @FXML
    private Label joinInvalidWarning;
    @FXML
    private ListView<String> recentEventsListView;
    private List<Event> recentEventsList = new ArrayList<>();
    @FXML
    private Button admin;
    @FXML
    private Button settings;
    @FXML
    private Button createButton;
    @FXML
    private Button joinButton;
    private ResourceBundle bundle = ResourceBundle.getBundle("bundles.language");

    @FXML
    private void initialize() {
        initializeRecentEventsListView();
        initializeCreateTextField();
        initializeJoinTextField();
        initializeVisibility();
        initializeRecentEventsListSelection();
    }

    private void initializeRecentEventsListView() {
        List<String> recentEventNames = new ArrayList<>();
        for (Event event : getRecentEvents()) {
            if (event != null) {
                recentEventNames.add(event.getEventName());
            }
        }
        recentEventsListView.getItems().addAll(recentEventNames);
    }

    private void initializeCreateTextField() {
        createTextField.setOnKeyPressed(event -> {
            if (event.getCode().equals(KeyCode.ENTER)) {
                handleCreateClick(null);
            }
        });
    }

    private void initializeJoinTextField() {
        joinTextField.setOnKeyPressed(event -> {
            if (event.getCode().equals(KeyCode.ENTER)) {
                handleJoinClick(null);
            }
        });
    }

    private void initializeVisibility() {
        invalidCredentials.setVisible(false);
        validCredentials.setVisible(false);
    }

    private void initializeRecentEventsListSelection() {
        recentEventsListView.setOnKeyPressed(event -> {
            if (event.getCode().equals(KeyCode.ENTER)) {
                handleRecentEventSelection();
            }
        });
    }

    private void handleRecentEventSelection() {
        try {
            int selectedIndex = recentEventsListView.getSelectionModel().getSelectedIndex();
            if (selectedIndex >= 0 && selectedIndex < recentEventsList.size()) {
                String inviteCode = recentEventsList.get(selectedIndex).getInviteCode();
                mainCtrl.setEventCode(inviteCode);
                mainCtrl.showEventScreen();
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Get recent events for start screen
     *
     * @return list containing recent events
     */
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

    /**
     * Update language function for start screen
     *
     * @param rb
     */
    public void updateLanguage(ResourceBundle rb) {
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

    /**
     * Refresh for start screen
     */
    public void refresh() {
        recentEventsList.clear();
        recentEventsListView.getItems().clear();
        List<String> recentEvents = new ArrayList<>();
        recentEventsList.addAll(getRecentEvents());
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
        try {
            if (event.getClickCount() == 1) {
                // Retrieve the selected event from the ListView
                String selectedEvent = recentEventsListView.getSelectionModel().getSelectedItem();

                // Navigate to the Event page, passing information about the selected event
                String inviteCode = recentEventsList.get(recentEventsListView
                        .getSelectionModel().getSelectedIndex()).getInviteCode();
                Event event1 = server.getEvent(inviteCode);
                writeConfigEvents(event1);
                mainCtrl.setEventCode(inviteCode);
                mainCtrl.showEventScreen();
            }
        } catch (Exception ignored) {
        }
    }

    void navigateToEventPage(String selectedEvent) {
        mainCtrl.setEventCode(selectedEvent);
        mainCtrl.showEventScreen();
    }

    @FXML
    private void handleCreateClick(ActionEvent event) {
        // Navigate to the page of the event

        if (createTextField.getText().isEmpty()) {
            // If it's empty, show the prompt label
            createWarning.setVisible(true);
        } else {
            // If not empty, navigate to the contact detail page
            navigateCreateToContactDetailPage();
        }
    }

    private void navigateCreateToContactDetailPage() {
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
        String eventCode = joinTextField.getText();
        if (eventCode.isEmpty()) {
            joinInvalidWarning.setVisible(false);
            joinEmptyWarning.setVisible(true);
        } else if (server.getEvent(eventCode) == null) {
            joinInvalidWarning.setVisible(true);
            joinEmptyWarning.setVisible(false);
        } else {
            navigateJoinToContactDetailPage(eventCode);
        }
    }

    @FXML
    void handleSettings(ActionEvent event) {
        mainCtrl.showSettingsScreen();
    }

    private void navigateJoinToContactDetailPage(String eventCode) {
        ContactDetailsCtrl contactDetailsCtrl = mainCtrl.getContactDetailsCtrl();

        contactDetailsCtrl.setJoin(true);
        contactDetailsCtrl.setEventCode(eventCode);
        contactDetailsCtrl.setEvent(server.getEvent(eventCode));

        contactDetailsCtrl.refresh();
        mainCtrl.showContactDetailsScreen();
    }

    /**
     * action to go to admin page
     *
     * @param event the event that is connected to the button
     */
    @FXML
    void handleAdmin(ActionEvent event) {
        // Navigate to the page of the event
        mainCtrl.showAdminPasswordScreen();
//        navigateToAdminPasswordPage();
    }

    /**
     * a method to navigate to the admin password page
     */
    private void navigateToAdminPasswordPage() {
        Stage stage = (Stage) admin.getScene().getWindow();
        try {

            FXMLLoader loader = new FXMLLoader(getClass()
                    .getResource("/client/scenes/AdminPasswordPage.fxml"));
            Parent adminRoot = loader.load();
            var adminScene = new Scene(adminRoot);
            adminScene.getStylesheets()
                    .add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());
            stage.setScene(adminScene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Event setter
     *
     * @param eventName
     */
    public void setEvent(Event eventName) {
    }

    /**
     * Event getter
     *
     * @param eventCode
     */
    public void setEventCode(String eventCode) {
    }

    /**
     * Event name setter
     *
     * @param eventName
     */
    public void setEventName(String eventName) {
    }

    /**
     * Test if the email you have is valid
     *
     * @param actionEvent
     */
    public void handleETestCredentials(ActionEvent actionEvent) {
        if (mainCtrl.isValidEmailCredentials) {
            validCredentials.setVisible(true);
            invalidCredentials.setVisible(false);
        } else {
            validCredentials.setVisible(false);
            invalidCredentials.setVisible(true);
        }
    }
}
