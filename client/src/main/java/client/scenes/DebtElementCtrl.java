package client.scenes;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Event;
import commons.Participant;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class DebtElementCtrl implements EventSetter{
    private Participant participant1;
    private Participant participant2;
    private Event event;
    private String eventCode;
    private String eventName;

    private String subText;

    @FXML
    private Button expandButton;

    @FXML
    private VBox expandedContent;

    @FXML
    private Label extraTextLabel;

    @FXML
    private ImageView icon1;

    @FXML
    private ImageView icon2;

    @FXML
    private HBox root;

    @FXML
    private Button settleButton;

    @FXML
    private Label mainText;
    @Inject
    ServerUtils server;

    public void setUp(){
        if (participant1 != null
                && participant2 != null
                && participant1.getDebts() != null
                && participant2.getDebts() != null
                && participant1.getName() != null
                && participant2.getName() != null
        ){
            mainText.setText(participant1.getName()
                    + "gives "
                    + participant1.getDebts().get(participant2.getName())
                    + " to "
                    + participant2.getName());
            extraTextLabel.setText(" ");
        }
        if (participant2.getIban() != null) {
            subText = "Bank information available:\nAccount holder: "
                    + participant2.getName()
                    + "\n"
                    +"IBAN: " + participant2.getIban()
                    + "\n"
                    + "Bic: " + participant2.getBic()
                    + "\n"
                    + "E-mail configured: " + participant1.getEmail();
            extraTextLabel.setText(subText);
        }
    }
    @FXML
    void settleDebt(ActionEvent actionEvent) {
        participant1.getDebts().put(participant2.getName(),(long) 0);
        server.updateEvent(eventName, event);
    }


    @FXML
    void expandElement(ActionEvent event) {
        // Toggle visibility of the expanded content
        expandedContent.setVisible(!expandedContent.isVisible());

        // Set the extra text
        if (expandedContent.isVisible()) {
            expandButton.setText("▼");
        } else {
            expandButton.setText("▶");
        }

        // Get the parent container (HBox)
        HBox parentContainer = root;

        // If the expanded content is visible, increase the preferred height of the parent container
        if (expandedContent.isVisible()) {
            parentContainer.setPrefHeight(100);
        } else {
            // If the expanded content is not visible, decrease the preferred height of the parent container
            parentContainer.setPrefHeight(40);
        }
    }



    public Participant getParticipant1() {
        return participant1;
    }

    public void setParticipant1(Participant participant1) {
        this.participant1 = participant1;
    }

    public Participant getParticipant2() {
        return participant2;
    }

    public void setParticipant2(Participant participant2) {
        this.participant2 = participant2;
    }

    public Button getExpandButton() {
        return expandButton;
    }

    public void setExpandButton(Button expandButton) {
        this.expandButton = expandButton;
    }

    public VBox getExpandedContent() {
        return expandedContent;
    }

    public void setExpandedContent(VBox expandedContent) {
        this.expandedContent = expandedContent;
    }

    public Label getExtraTextLabel() {
        return extraTextLabel;
    }

    public void setExtraTextLabel(Label extraTextLabel) {
        this.extraTextLabel = extraTextLabel;
    }

    public ImageView getIcon1() {
        return icon1;
    }

    public void setIcon1(ImageView icon1) {
        this.icon1 = icon1;
    }

    public ImageView getIcon2() {
        return icon2;
    }

    public void setIcon2(ImageView icon2) {
        this.icon2 = icon2;
    }

    public HBox getRoot() {
        return root;
    }

    public void setRoot(HBox root) {
        this.root = root;
    }

    public Button getSettleButton() {
        return settleButton;
    }

    public void setSettleButton(Button settleButton) {
        this.settleButton = settleButton;
    }

    public Label getTextLabel() {
        return mainText;
    }

    public void setTextLabel(String labelText) {
        this.mainText = new Label(labelText);
    }

    public void setTextLabel(Label textLabel) {
        this.mainText = textLabel;
    }

    @Override
    public void setEvent(Event event) {
        this.event = event;
    }

    @Override
    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
    }

    @Override
    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

}
