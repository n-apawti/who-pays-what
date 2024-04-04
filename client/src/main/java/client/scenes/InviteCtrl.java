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

import java.lang.reflect.InvocationTargetException;
import java.util.ResourceBundle;
import java.util.Timer;

import static client.scenes.MainCtrl.readConfigValue;

public class InviteCtrl {

    @FXML
    public TextField emailTo;
    @FXML
    public Label sentSuccessful;
    @FXML
    public Label emailWarning;
    @FXML
    public Label validCredentials;
    @FXML
    public Label invalidCredentials;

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

    public void updateLanguage(ResourceBundle rb) {
        bundle = rb;
        sendInvitesButton.setText(bundle.getString("sendInvitesButton"));
        backButton.setText(bundle.getString("backToEventPageButton"));
        inviteCodeText.setText(bundle.getString("inviteCodeText"));
        invitePeopleText.setText(bundle.getString("invitePeopleText"));
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public void refresh() {
        emailTo.setText("");
        validCredentials.setVisible(false);
        invalidCredentials.setVisible(false);
        sentSuccessful.setVisible(false);
        emailWarning.setVisible(false);
        inviteLabel.setText(mainCtrl.getEventCode());
    }


    @FXML
    private void handleBackToEventPage() {
        mainCtrl.showEventScreen();
    }

    @FXML
    public void handleEmailInvite(ActionEvent actionEvent) {
        String serverUrl = readConfigValue("splitty.server.url");
        String emailAddressTo = emailTo.getText();
        emailWarning.setVisible(emailAddressTo.isEmpty());

        Email email = EmailBuilder.startingBlank()
                .from("OOPP-Team-60", "ooppteam60@gmail.com")
                .to("", emailAddressTo)
                .withSubject("Invitation to an Event")
                .withPlainText("Hello,\nYou have been invited to join the following event. Use the invite code below to join\n"
                        + mainCtrl.getEventCode() + "\nServer url: " + serverUrl)
                .buildEmail();

        String host = readConfigValue("Host");
        String portString = readConfigValue("Port");
        int port;
        try{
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
        } catch (MailInvalidAddressException e){
            emailWarning.setVisible(true);
        }

    }

    public void handleETestCredentials(ActionEvent actionEvent) {
        Email email = EmailBuilder.startingBlank()
                .from("OOPP-Team-60", "ooppteam60@gmail.com")
                .to("", "exemplary@gmail.com")
                .withSubject("")
                .withPlainText("")
                .buildEmail();

        String host = readConfigValue("Host");
        String portString = readConfigValue("Port");
        int port;
        try{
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
            validCredentials.setVisible(true);
            invalidCredentials.setVisible(false);
        } catch (MailInvalidAddressException e){
            validCredentials.setVisible(false);
            invalidCredentials.setVisible(true);
        }
    }
}
