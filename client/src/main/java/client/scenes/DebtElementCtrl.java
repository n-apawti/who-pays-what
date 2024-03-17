package client.scenes;

import commons.Participant;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class DebtElementCtrl {
    private Participant participant1;
    private Participant participant2;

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
    private Label textLabel;

    @FXML
    void settleDebt(ActionEvent event) {

    }


    @FXML
    void expandElement(ActionEvent event) {
        // Toggle visibility of the expanded content
        expandedContent.setVisible(!expandedContent.isVisible());

        // Set the extra text
        if (expandedContent.isVisible()) {
            extraTextLabel.setText("Extra text to show when expanded.");
        } else {
            extraTextLabel.setText(""); // Clear the text when collapsed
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
        return textLabel;
    }

    public void setTextLabel(String labelText) {
        this.textLabel = new Label(labelText);
    }

    public void setTextLabel(Label textLabel) {
        this.textLabel = textLabel;
    }
}
