package client.scenes;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Event;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.text.Text;

import java.util.ResourceBundle;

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

    public void refresh() {
        inviteLabel.setText(mainCtrl.getEventCode());
    }


    @FXML
    private void handleBackToEventPage() {
        mainCtrl.showEventScreen();
    }
}
