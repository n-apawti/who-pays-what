package client.scenes;

import client.MyFXML;
import client.MyModule;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import com.google.inject.Injector;
import commons.Event;
import commons.Participant;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;

import static com.google.inject.Guice.createInjector;

public class ContactDetailsCtrl implements EventSetter {
    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);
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
    private String eventName;
    private String eventCode;
    private Event event;
    //this represents if the user is editing a participant
    private boolean edit = false;
    private long participantId;
    private String origin = "";

    @Inject
    ServerUtils server;

    @FXML
    public void initialize(){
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
            if(server.getEvent(eventCode) == null){
                server.addEvent(event);
            }
            eventCode = event.getInviteCode();
            Participant participant = new Participant(name, email, iban, bic, debts);

//            ServerUtils.addParticipant(eventCode, participant);
            if(edit){
                server.updateParticipant(eventCode, participantId, participant);
                edit = false;
            }else {
                server.addParticipant(eventCode, participant);
            }
            this.event = server.getEvent(eventCode);

            System.out.println(name);
            System.out.println(email);
            System.out.println(iban);
            System.out.println(bic);

            // All fields are filled, navigate to the Event page
            navigateToEventPage(eventName);
        }

        // Pass contact details to the Event page and add the person as a Participant
        // You need to implement this part based on your application's logic

    }


    private void navigateToEventPage(String selectedEvent) {
        try {
            // Load the Event page FXML file
            var eventPageRoot = FXML.load(EventCtrl.class, "client", "scenes", "Event.fxml");

            // Get the controller instance of the Event page
            EventCtrl eventPageController = (EventCtrl) eventPageRoot.getKey();

            // Pass information about the selected event to the Event page controller
            eventPageController.setEventName(selectedEvent);
            eventPageController.setEvent(event);
            eventPageController.setEventCode(eventCode);
            eventPageController.initializee();

            // Create a new scene with the loaded root node
            var eventPageScene = new Scene(eventPageRoot.getValue());

            // Get the stage from the current scene
            var stage = (Stage) nameTextField.getScene().getWindow();
            eventPageScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());

            // Set the new scene to the stage
            stage.setScene(eventPageScene);

            // Optionally, set the title of the stage
            stage.setTitle(selectedEvent);

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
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
        try {
            // Load the Event page FXML file
            var startScreenRoot = FXML.load(StartScreenCtrl.class, "client", "scenes", "StartScreen.fxml");

            // Get the controller instance of the Event page
            StartScreenCtrl startScreenCtrl = (StartScreenCtrl) startScreenRoot.getKey();

            // Create a new scene with the loaded root node
            var startScreenScene = new Scene(startScreenRoot.getValue());
            startScreenScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());


            // Get the stage from the current scene
            var stage = (Stage) nameTextField.getScene().getWindow();

            // Set the new scene to the stage
            stage.setScene(startScreenScene);

            // Optionally, set the title of the stage
            stage.setTitle("Start Page");

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
