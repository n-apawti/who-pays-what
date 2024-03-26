package client.scenes;

import client.MyFXML;
import client.MyModule;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import com.google.inject.Injector;
import commons.Event;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.ResourceBundle;

import static com.google.inject.Guice.createInjector;

public class InviteCtrl {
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

    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
        inviteLabel.setText(eventCode);
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }
    @FXML
    private void handleBackToEventPage() {
        mainCtrl.showEventScreen();
    }
}
