package client.scenes;

import client.utils.ServerConfig;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Event;
import commons.Participant;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.simplejavamail.api.email.Email;
import org.simplejavamail.api.mailer.Mailer;
import org.simplejavamail.api.mailer.config.TransportStrategy;
import org.simplejavamail.email.EmailBuilder;
import org.simplejavamail.mailer.MailerBuilder;

import java.util.*;

import static client.scenes.MainCtrl.*;

public class ContactDetailsCtrl implements EventSetter {

    @FXML
    private Button existingParticipantButton;
    @FXML
    private Label existingParticipantText;
    private ResourceBundle bundle =
            ResourceBundle.getBundle("bundles.language", Locale.getDefault());

    private ServerConfig config;

    /**
     * @param rb The bundle from which to get strings
     */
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

    /**
     * @param server   Server that will be injected
     * @param mainCtrl Main controller that will be injected
     * @param config   Server Config that will be injected
     */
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
    private boolean join = false;


    private boolean edit = false;
    private long participantId;

    private Participant participant;
    private String origin = "";

    /**
     * Method to be called when navigating to this page to initialize
     * or update variables
     */
    @FXML
    public void refresh() {
        deleteButton.setVisible(edit);
        existingParticipantText.setVisible(join);
        existingParticipantButton.setVisible(join);
        deleteButton.setText(bundle.getString("deleteButton"));
        nameWarning.setVisible(false);
        emailWarning.setVisible(false);
        ibanWarning.setVisible(false);
        bicWarning.setVisible(false);
    }

    /**
     * @param event Event of which the participant is
     */
    // Setter method for user input
    @Override
    public void setEvent(Event event) {
        this.event = event;
        // You can use this.userInput to access the user input in other methods of this controller
        System.out.println(event);
    }

    /**
     * @param userInput The eventname the user filled in in the startscreen
     */
    @Override
    public void setEventName(String userInput) {
        this.eventName = userInput;
        // You can use this.userInput to access the user input in other methods of this controller
    }

    /**
     * @param userInput The eventcode the user selected
     */
    @Override
    public void setEventCode(String userInput) {
        this.eventCode = userInput;
        // You can use this.userInput to access the user input in other methods of this controller
        System.out.println(eventCode);
    }

    /**
     * @param origin The origin that the user opened this page from
     */
    public void setOrigin(String origin) {
        this.origin = origin;
    }

    /**
     * @param participant The participant from which to fill in the contact detail fields
     */
    public void setParticipantDetails(Participant participant) {
        nameTextField.setText(participant.getName());
        emailTextField.setText(participant.getEmail());
        ibanTextField.setText(participant.getIban());
        bicTextField.setText(participant.getBic());
        participantId = participant.getId();
        edit = true;
    }

    /**
     * Creates or updates the participant, and can send an e-mail invite.
     */
    @FXML
    public void handleOkButton() {
        String name = nameTextField.getText();
        String email = emailTextField.getText();
        String iban = ibanTextField.getText();
        String bic = bicTextField.getText();

        if (name.isEmpty() || email.isEmpty() || iban.isEmpty() || bic.isEmpty()) {
            nameWarning.setVisible(name.isEmpty());
            emailWarning.setVisible(email.isEmpty());
            ibanWarning.setVisible(iban.isEmpty());
            bicWarning.setVisible(bic.isEmpty());
            return;
        }
        if (edit) {
            participant.setName(name);
            participant.setEmail(email);
            participant.setIban(iban);
            participant.setBic(bic);
            server.updateParticipant(mainCtrl.getEventCode(), participant.getId(), participant);
            edit = false;
        } else if (create) {
            Map<Long, Double> debts = new HashMap<>();
            Participant newParticipant = new Participant(name, email, iban, bic, debts);
            Event newEvent = server.addEvent(new Event(eventName));
            mainCtrl.writeConfigEvents(newEvent);
            server.addParticipant(newEvent.getInviteCode(), newParticipant);
            mainCtrl.setEventCode(newEvent.getInviteCode());
            create = false;

        } else {
            Optional<Participant> sameEmailParticipant = event.getParticipants().stream()
                    .filter(x -> x.getEmail().equalsIgnoreCase(email))
                    .findFirst();
            mainCtrl.setEventCode(eventCode);
            if (sameEmailParticipant.isPresent()) {
                participant = sameEmailParticipant.get();
                participant.setName(name);
                participant.setEmail(email);
                participant.setIban(iban);
                participant.setBic(bic);
                server.updateParticipant(eventCode, participant.getId(), participant);
            } else {
                Map<Long, Double> debts = new HashMap<>();
                Participant newParticipant = new Participant(name, email, iban, bic, debts);
                server.addParticipant(eventCode, newParticipant);
                if (!join && mainCtrl.isValidEmailCredentials) {
                    if (newParticipant.isValidEmail(email)
                            && sendInviteEmail(name, email)) {
                        mainCtrl.getEventCtrl().emailSentSuccesful();
                    } else {
                        mainCtrl.getEventCtrl().emailSentFailed();
                    }
                }
            }
            join = false;
        }
        clearTextFields();
        navigateToEventPage();
    }

    /**
     * @param actionEvent opens an event via invite code
     */
    public void joinExistingEvent(ActionEvent actionEvent) {
        mainCtrl.setEventCode(eventCode);
        join = false;
        navigateToEventPage();
    }

    private boolean sendInviteEmail(String name, String emailTo) {
        String serverUrl = mainCtrl.readConfigValue("splitty.server.url");

        Email email = EmailBuilder.startingBlank()
                .from("OOPP-Team-60", "ooppteam60@gmail.com")
                .to("", emailTo)
                .withSubject("Invitation to an Event")
                .withPlainText("Hello " + name +
                        ",\nYou have been invited to join the following event."
                        + " Use the invite code below to join\n"
                        + mainCtrl.getEventCode() + "\nServer url: " + serverUrl)
                .buildEmail();

        String host = mainCtrl.readConfigValue("Host");
        String portString = mainCtrl.readConfigValue("Port");
        int port;
        try {
            port = Integer.parseInt(portString);
        } catch (NumberFormatException e) {
            System.out.println("Invalid port number. Please enter a valid port.");
            return false;
        }
        String username = mainCtrl.readConfigValue("FromEmail");
        String password = mainCtrl.readConfigValue("EmailPassword");

        Mailer mailer = MailerBuilder
                .withSMTPServer(host, port, username, password)
                .withTransportStrategy(TransportStrategy.SMTP_TLS)
                .buildMailer();

        try {
            mailer.sendMail(email);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Deletes the participant currently selected, after showing a confirmation dialog.
     */
    public void deleteParticipant() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(bundle.getString("confirmDeletion"));
        alert.setHeaderText(bundle.getString("deleteParticipant?"));
        alert.setContentText(bundle.getString("okOrCancelParticipant"));
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                server.removeParticipant(mainCtrl.getEventCode(), participant.getId());
                clearTextFields();
                edit = false;
                create = false;
                alert.close();
                navigateToEventPage();
            } else {
                alert.close();
                System.out.println("Cancelled event deletion");
            }
        });
    }

    private void navigateToEventPage() {
        mainCtrl.showEventScreen();
    }

    /**
     * Navigates to the page that the user arrived here from
     */
    @FXML
    public void handleAbortButton() {
        // Close the current window and return to the StartPage
        clearTextFields();

        if (edit) {
            edit = false;
            navigateToEventPage();
        } else if (create || join) {
            create = false;
            join = false;
            navigateToStartPage();
        } else {
            // if adding a participant
            navigateToEventPage();
        }
    }

    private void clearTextFields() {
        nameTextField.setText("");
        emailTextField.setText("");
        ibanTextField.setText("");
        bicTextField.setText("");
    }

    private void navigateToStartPage() {
        mainCtrl.showStartScreen();
    }

    /**
     * @return returns if creation is true
     */
    public boolean isCreate() {
        return create;
    }

    /**
     * @param create creation
     */
    public void setCreate(boolean create) {
        this.create = create;
    }

    /**
     * @param join sets join
     */
    public void setJoin(boolean join) {
        this.join = join;
    }

    /**
     * @param edit sets edit
     */
    public void setEdit(boolean edit) {
        this.edit = edit;
    }

    /**
     * @return returns current participant
     */
    public Participant getParticipant() {
        return participant;
    }

    /**
     * @param participant sets current participant
     */
    public void setParticipant(Participant participant) {
        this.participant = participant;
    }
}
