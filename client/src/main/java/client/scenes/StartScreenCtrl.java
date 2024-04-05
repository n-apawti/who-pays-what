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

import static com.google.inject.Guice.createInjector;

public class StartScreenCtrl {
    @Inject
    public StartScreenCtrl(ServerUtils server, MainCtrl mainCtrl, ServerConfig config) {
        this.server = server;
        this.mainCtrl = mainCtrl;
        this.config = config;
    }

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

        intializeExtracted(createWarning,createTextField,joinEmptyWarning,joinInvalidWarning,recentEventsListView, joinTextField);
    }

    void intializeExtracted(Label createWarning, TextField createTextField, Label joinEmptyWarning, Label joinInvalidWarning, ListView<String> recentEventsListView, TextField joinTextField) {
        // the recent events are not user specific, so we need to improve this
        List<String> recentEvents = new ArrayList<>();
        recentEventsList.addAll(getRecentEvents());
        for (Event event : recentEventsList) {
            if(event != null) recentEvents.add(event.getEventName());
        }
        recentEventsListView.getItems().addAll(recentEvents);

        createWarning.setVisible(false);
        joinEmptyWarning.setVisible(false);
        joinInvalidWarning.setVisible(false);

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


        recentEventsListView.setOnKeyPressed(event -> {
            if(event.getCode().equals(KeyCode.ENTER)){
               try{
                   // Navigate to the Event page, passing information about the selected event
                   String invitecode = recentEventsList.get(recentEventsListView.getSelectionModel().getSelectedIndex()).getInviteCode();
                   mainCtrl.setEventCode(invitecode);
                   mainCtrl.showEventScreen();
               } catch (Exception e){}
            }
        });
    }

    public List<Event> getRecentEvents() {
        Properties prop = new Properties();
        List<Event> events = new ArrayList<>();
        try (FileInputStream in = new FileInputStream("config.txt")) {
            prop.load(in);
            for(int i=1;i<7;i++){
                String eventCode = prop.getProperty("EventCode"+i);
                if(eventCode == "null"){
                    break;
                }
                Event event = server.getEvent(eventCode);
                events.add(event);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return events;
    }

    public void updateLanguage(ResourceBundle rb){
        updateLanguageLogic(createButton, joinButton, admin, settings, createTextField, joinTextField, createWarning, joinEmptyWarning, joinInvalidWarning, rb);
        refresh();
    }

    public void updateLanguageLogic(Button createButton, Button joinButton, Button admin, Button settings, TextField createTextField, TextField joinTextField, Label createWarning, Label joinEmptyWarning, Label joinInvalidWarning, ResourceBundle rb) {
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
    }

    public void refresh() {
        refreshLogic(recentEventsList, recentEventsListView, createTextField, joinTextField, createWarning, joinEmptyWarning, joinInvalidWarning, getRecentEvents());
    }

    void refreshLogic(List<Event> recentEventsList, ListView<String> recentEventsListView, TextField createTextField, TextField joinTextField, Label createWarning, Label joinEmptyWarning, Label joinInvalidWarning, List<Event> recentEventsNew) {
        recentEventsList.clear();
        recentEventsListView.getItems().clear();
        List<String> recentEvents = new ArrayList<>();
        recentEventsList.addAll(recentEventsNew);
        for (Event event : recentEventsList) {
            if(event!=null) recentEvents.add(event.getEventName());
        }
        recentEventsListView.getItems().addAll(recentEvents);
        createTextField.setText("");
        joinTextField.setText("");

        createWarning.setVisible(false);
        joinEmptyWarning.setVisible(false);
        joinInvalidWarning.setVisible(false);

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
                String invitecode = recentEventsList.get(recentEventsListView.getSelectionModel().getSelectedIndex()).getInviteCode();
                mainCtrl.setEventCode(invitecode);
                mainCtrl.showEventScreen();
            }
        } catch(Exception e){}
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
        if(!recentEventsListView.getItems().contains(userEvent.getEventName()) &&  userEvent != null){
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

    public void writeConfigEvents(Event event){
        String language = config.getLanguage();
        String currency = config.getCurrency();
        String colorScheme = config.getColorScheme();
        String serverUrl = config.getServer();
        String eventCode1 = config.getEventCodes().get(0);
        String eventCode2 = config.getEventCodes().get(1);
        String eventCode3 = config.getEventCodes().get(2);
        String eventCode4 = config.getEventCodes().get(3);
        String eventCode5 = config.getEventCodes().get(4);
        String eventCode6 = config.getEventCodes().get(5);


        Properties prop = new Properties();
        try{
            Writer writer = new OutputStreamWriter(new FileOutputStream("config.txt"), "UTF-8");
            prop.setProperty("Language", language);
            prop.setProperty("Currency", currency);
            prop.setProperty("ColorScheme", colorScheme);
            prop.setProperty("splitty.server.url", serverUrl);
            prop.setProperty("EventCode2", eventCode1);
            prop.setProperty("EventCode3", eventCode2);
            prop.setProperty("EventCode4", eventCode3);
            prop.setProperty("EventCode5", eventCode4);
            prop.setProperty("EventCode6", eventCode5);
            prop.setProperty("EventCode1", eventCode6);
            prop.setProperty("EventCode1", event.getInviteCode());
            prop.store(writer, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setCreateWarning(Label createWarning) {
        this.createWarning = createWarning;
    }

    public void setCreateTextField(TextField createTextField) {
        this.createTextField = createTextField;
    }
}
