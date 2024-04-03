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
import org.simplejavamail.mailer.MailerBuilder;

import java.util.ResourceBundle;

public class InviteCtrl {

    @FXML
    public TextField emailTo;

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
    private String eventCode;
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
        inviteLabel.setText(mainCtrl.getEventCode());
    }


    @FXML
    private void handleBackToEventPage() {
        mainCtrl.showEventScreen();
    }

    @FXML
    public void handleEmailInvite(ActionEvent actionEvent) {
        Email email = EmailBuilder.startingBlank()
                .from("OOPP-Team-60", "ooppteam60@gmail.com")
                .to("", emailTo.getText())
                .withSubject("Invitation to an Event")
                .withPlainText("Hello you have been invited to join the following event. Use the invite code below to join\n" + eventCode)
                .buildEmail();

        Mailer mailer = MailerBuilder
                .withSMTPServer("smtp.mailersend.net", 587, "MS_Ckr3TU@trial-pr9084z1o7egw63d.mlsender.net", "CRpfuj7dhrevHf1D")
                .withTransportStrategy(TransportStrategy.SMTP_TLS)
                .buildMailer();

        // Send the email
        try {
            mailer.sendMail(email);
        } catch (Exception e){
            System.out.println(e.getCause());
            e.printStackTrace();
        }
        System.out.println("Email sent successfully!");
    }
}
