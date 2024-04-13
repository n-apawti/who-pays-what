package client.scenes;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Event;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import org.simplejavamail.api.email.Email;
import org.simplejavamail.api.mailer.Mailer;
import org.simplejavamail.api.mailer.config.TransportStrategy;
import org.simplejavamail.email.EmailBuilder;
import org.simplejavamail.mailer.MailInvalidAddressException;
import org.simplejavamail.mailer.MailerBuilder;

import java.util.ResourceBundle;

import static client.scenes.MainCtrl.readConfigValue;

public class InviteCtrl {

    @FXML
    private TextField emailTo;
    @FXML
    private Label sentSuccessful;
    @FXML
    private Label emailWarning;

    /**
     * Constructor for the InviteCtrl
     * @param server ServerUtils object
     * @param mainCtrl MainCtrl object
     */
    @Inject
    public InviteCtrl(ServerUtils server, MainCtrl mainCtrl) {
        this.server = server;
        this.mainCtrl = mainCtrl;
    }

    private final ServerUtils server;
    private final MainCtrl mainCtrl;

    @FXML
    private Button backButton;
    @FXML
    private Label inviteLabel;
    @FXML
    private Button sendInvitesButton;
    @FXML
    private Text inviteCodeText;
    @FXML
    private Text invitePeopleText;

    private String eventName;
    private Event event;
    private ResourceBundle bundle = ResourceBundle.getBundle("bundles.language");

    /**
     * Method to update the language of the InviteCtrl
     * @param rb ResourceBundle object
     */
    public void updateLanguage(ResourceBundle rb) {
        bundle = rb;
        sendInvitesButton.setText(bundle.getString("sendInvitesButton"));
        backButton.setText(bundle.getString("backToEventPageButton"));
        inviteCodeText.setText(bundle.getString("inviteCodeText"));
        invitePeopleText.setText(bundle.getString("invitePeopleText"));
    }

    /**
     * Method to set the event
     * @param event String object
     */
    public void setEvent(Event event) {
        this.event = event;
    }

    /**
     * refresh method to clear the email field and hide the sentSuccessful label
     */
    public void refresh() {
        emailTo.setText("");
        sentSuccessful.setVisible(false);
        emailWarning.setVisible(false);
        inviteLabel.setText(mainCtrl.getEventCode());
        if (!mainCtrl.isValidEmailCredentials) {
            sendInvitesButton.setDisable(true);
            sendInvitesButton.setStyle("-fx-opacity: 0.5;");
        }
    }

    /**
     * Method to handle the back button
     */
    @FXML
    private void handleBackToEventPage() {
        mainCtrl.showEventScreen();
    }

    /**
     * Method to handle the send invites button
     * @param actionEvent ActionEvent object
     */
    @FXML
    public void handleEmailInvite(ActionEvent actionEvent) {
        String serverUrl = readConfigValue("splitty.server.url");
        String emailAddressTo = emailTo.getText();
        emailWarning.setVisible(emailAddressTo.isEmpty());

        Email email = EmailBuilder.startingBlank()
                .from("OOPP-Team-60", "ooppteam60@gmail.com")
                .to("", emailAddressTo)
                .withSubject("Invitation to an Event")
                .withPlainText("Hello,\nYou have been invited to join the following event." +
                        " Use the invite code below to join\n"
                        + mainCtrl.getEventCode() + "\nServer url: " + serverUrl)
                .buildEmail();

        String host = readConfigValue("Host");
        String portString = readConfigValue("Port");
        int port;
        try {
            port = Integer.parseInt(portString);
        } catch (NumberFormatException e) {
            System.out.println("Invalid port number. Please enter a valid port.");
            return;
        }
        String username = readConfigValue("FromEmail");
        String password = readConfigValue("EmailPassword");

        Mailer mailer = MailerBuilder
                .withSMTPServer(host, port, username, password)
                .withTransportStrategy(TransportStrategy.SMTP_TLS)
                .buildMailer();

        // Send the email
        try {
            mailer.sendMail(email);
            sentSuccessful.setVisible(true);
            emailWarning.setVisible(false);
            Thread timerThread = new Thread(() -> {
                try {
                    Thread.sleep(3000); //Wait for 3 sec
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                sentSuccessful.setVisible(false);
            });
            timerThread.start();
        } catch (MailInvalidAddressException e) {
            emailWarning.setVisible(true);
        }
    }
}
