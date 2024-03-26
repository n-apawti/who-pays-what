package client.scenes;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Event;
import commons.Participant;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

public class ContactDetailsCtrl implements EventSetter {

    private ResourceBundle bundle = ResourceBundle.getBundle("bundles.language", Locale.getDefault());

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
    }

    @Inject
    public ContactDetailsCtrl(ServerUtils server, MainCtrl mainCtrl) {
        this.server = server;
        this.mainCtrl = mainCtrl;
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
    private String eventName;
    private String eventCode;
    private Event event;
    //this represents if the user is editing a participant
    private boolean create = false;

    private boolean edit = false;
    private long participantId;
    private String origin = "";

    @FXML
    public void refresh(){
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
        System.out.println(eventName);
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
    private void handleOkButton() {
        // Retrieve contact details
        String name = nameTextField.getText();
        String email = emailTextField.getText();
        String iban = ibanTextField.getText();
        String bic = bicTextField.getText();
        Map<String, Double> debts = new HashMap<>();

        Event event1 = new Event();
        // Check if any of the fields are empty
        if (name.isEmpty() || email.isEmpty() || iban.isEmpty() || bic.isEmpty()) {
            if(name.isEmpty()){
                nameWarning.setVisible(true);
            } else{
                nameWarning.setVisible(false);
            }
            if(email.isEmpty()){
                emailWarning.setVisible(true);
            } else{
                emailWarning.setVisible(false);
            }
            if(iban.isEmpty()){
                ibanWarning.setVisible(true);
            } else{
                ibanWarning.setVisible(false);
            }
            if(bic.isEmpty()){
                bicWarning.setVisible(true);
            } else{
                bicWarning.setVisible(false);
            }
        } else {

//            if(server.getEvent(eventCode) == null){
//                server.addEvent(event);
//            }
//            eventCode = event.getInviteCode();

            Participant participant = new Participant(name, email, iban, bic, debts);

//            ServerUtils.addParticipant(eventCode, participant);
            if (create){
                Event newEvent = server.addEvent(new Event(eventName));
                server.addParticipant(newEvent.getInviteCode(), participant);
                mainCtrl.setEventCode(newEvent.getInviteCode());
                create = false;
            } else if(edit){
                server.updateParticipant(mainCtrl.getEventCode(), participantId, participant);
                edit = false;
            }else {
                server.addParticipant(mainCtrl.getEventCode(), participant);
            }
            this.event = server.getEvent(mainCtrl.getEventCode());

            System.out.println(name);
            System.out.println(email);
            System.out.println(iban);
            System.out.println(bic);

            nameTextField.setText(null);
            emailTextField.setText(null);
            ibanTextField.setText(null);
            bicTextField.setText(null);

            // All fields are filled, navigate to the Event page
            navigateToEventPage(eventName);
        }

        // Pass contact details to the Event page and add the person as a Participant
        // You need to implement this part based on your application's logic

    }


    private void navigateToEventPage(String selectedEvent) {
        mainCtrl.showEventScreen();
    }

    @FXML
    private void handleAbortButton() {
        // Close the current window and return to the StartPage
        System.out.println("aaa");
        //ServerUtils.removeEvent(userInput);

        if(origin.equals("Event")){
            navigateToEventPage(eventName);
            origin = "";
        }else navigateToStartPage();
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
