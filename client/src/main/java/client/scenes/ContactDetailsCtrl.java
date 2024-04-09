package client.scenes;

import client.utils.ServerConfig;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Event;
import commons.Participant;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.*;

public class ContactDetailsCtrl implements EventSetter {

    private ResourceBundle bundle = ResourceBundle.getBundle("bundles.language", Locale.getDefault());

    private ServerConfig config;
    public void updateLanguage(ResourceBundle rb) {
        // Load resource bundle based on the selected language
        bundle = rb;

        // Set text for UI components using keys from the resource bundle
        nameTextField.setText(bundle.getString("namePrompt"));
        nameWarning.setText(bundle.getString("nameWarning"));
        emailTextField.setText(bundle.getString("emailPrompt"));
        emailWarning.setText(bundle.getString("emailWarning"));
        ibanTextField.setText(bundle.getString("ibanPrompt"));
        ibanWarning.setText(bundle.getString("ibanWarning"));
        bicTextField.setText(bundle.getString("bicPrompt"));
        bicWarning.setText(bundle.getString("bicWarning"));
        okButton.setText(bundle.getString("okButton"));
        abortButton.setText(bundle.getString("abortButton"));
        clearTextFields();
    }

    @Inject
    public ContactDetailsCtrl(ServerUtils server, MainCtrl mainCtrl, ServerConfig config) {
        this.server = server;
        this.mainCtrl = mainCtrl;
        this.config = config;
    }

    private final ServerUtils server;
    private final MainCtrl mainCtrl;
    @FXML
    private TextField nameTextField;
    @FXML
    private TextField emailTextField;
    @FXML
    private TextField ibanTextField;
    @FXML
    private TextField bicTextField;
    @FXML
    private Label nameWarning;
    @FXML
    private Label emailWarning;
    @FXML
    private Label ibanWarning;
    @FXML
    private Label bicWarning;
    @FXML
    private Button okButton;
    @FXML
    private Button abortButton;
    @FXML
    private Button deleteButton;
    private String eventName;
    private String eventCode;
    private Event event;
    //this represents if the user is editing a participant
    private boolean create = false;

    private boolean edit = false;
    private long participantId;
    Participant participant;
    private String origin = "";

    @FXML
    public void refresh(){
        deleteButton.setVisible(edit);
        nameWarning.setVisible(false);
        emailWarning.setVisible(false);
        ibanWarning.setVisible(false);
        bicWarning.setVisible(false);
    }
    // Setter method for user input
    @Override
    public void setEvent(Event event) {
        this.event = event;
        // You can use this.userInput to access the user input in other methods of this controller
        System.out.println(event);
    }
    @Override
    public void setEventName(String userInput) {
        this.eventName = userInput;
        // You can use this.userInput to access the user input in other methods of this controller
    }
    @Override
    public void setEventCode(String userInput) {
        this.eventCode = userInput;
        // You can use this.userInput to access the user input in other methods of this controller
        System.out.println(eventCode);
    }
    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public void setParticipantDetails(Participant participant) {
        nameTextField.setText(participant.getName());
        emailTextField.setText(participant.getEmail());
        ibanTextField.setText(participant.getIban());
        bicTextField.setText(participant.getBic());
        participantId = participant.getId();
        edit = true;
    }

    @FXML
    public void handleOkButton() {
        String name = nameTextField.getText();
        String email = emailTextField.getText();
        String iban = ibanTextField.getText();
        String bic = bicTextField.getText();

        if (name.isEmpty() || email.isEmpty() || iban.isEmpty() || bic.isEmpty()){
            nameWarning.setVisible(name.isEmpty());
            emailWarning.setVisible(email.isEmpty());
            ibanWarning.setVisible(iban.isEmpty());
            bicWarning.setVisible(bic.isEmpty());
            return;
        }


        if (edit){
            participant.setName(name);
            participant.setEmail(email);
            participant.setIban(iban);
            participant.setBic(bic);
            server.updateParticipant(mainCtrl.getEventCode(), participant.getId(), participant);
            edit = false;
        } else if (create){
            Map<Long, Double> debts = new HashMap<>();
            Participant newParticipant = new Participant(name, email, iban, bic, debts);
            Event newEvent = server.addEvent(new Event(eventName));
            writeConfigEvents(newEvent);
            server.addParticipant(newEvent.getInviteCode(), newParticipant);
            mainCtrl.setEventCode(newEvent.getInviteCode());
            create = false;
        } else {
            Map<Long, Double> debts = new HashMap<>();
            Participant newParticipant = new Participant(name, email, iban, bic, debts);
            server.addParticipant(mainCtrl.getEventCode(),newParticipant);
        }
//        else {
//            if (create){
//                Event newEvent = server.addEvent(new Event(eventName));
//                server.addParticipant(newEvent.getInviteCode(), participant);
//                mainCtrl.setEventCode(newEvent.getInviteCode());
//                create = false;
//            } else if (edit){
//                server.updateParticipant(mainCtrl.getEventCode(), participantId, participant);
//                mainCtrl.setEventCode(mainCtrl.getEventCode());
//                edit = false;
//            } else {
//                server.addParticipant(mainCtrl.getEventCode(), participant);
//            }

            System.out.println(name);
            System.out.println(email);
            System.out.println(iban);
            System.out.println(bic);

            clearTextFields();

            // All fields are filled, navigate to the Event page
            navigateToEventPage();
        }

        public void deleteParticipant() {
        server.removeParticipant(mainCtrl.getEventCode(), participant.getId());
        clearTextFields();
        edit = false;
        create = false;
        navigateToEventPage();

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
            Writer writer = new OutputStreamWriter(new FileOutputStream("client/config.txt"), "UTF-8");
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

    private void navigateToEventPage() {
        mainCtrl.showEventScreen();
    }

    @FXML
    public void handleAbortButton() {
        // Close the current window and return to the StartPage
        //ServerUtils.removeEvent(userInput);
        clearTextFields();

        if(edit){
            edit = false;
            navigateToEventPage();
        } else if (create){
            create = false;
            navigateToStartPage();
        } else {
            // if adding a participant
            navigateToEventPage();
        }
    }

    private void clearTextFields(){
        nameTextField.setText("");
        emailTextField.setText("");
        ibanTextField.setText("");
        bicTextField.setText("");
    }

    private void navigateToStartPage() {
        mainCtrl.showStartScreen();
    }
    public boolean isCreate() {
        return create;
    }

    public void setCreate(boolean create) {
        this.create = create;
    }
    public boolean isEdit() {
        return edit;
    }

    public void setEdit(boolean edit) {
        this.edit = edit;
    }

}
