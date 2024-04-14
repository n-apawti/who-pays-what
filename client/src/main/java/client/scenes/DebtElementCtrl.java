package client.scenes;

import client.utils.ServerUtils;
import commons.Event;
import commons.Participant;
import commons.finance.Expense;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.simplejavamail.api.email.Email;
import org.simplejavamail.api.mailer.Mailer;
import org.simplejavamail.api.mailer.config.TransportStrategy;
import org.simplejavamail.email.EmailBuilder;
import org.simplejavamail.mailer.MailInvalidAddressException;
import org.simplejavamail.mailer.MailerBuilder;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Date;
import java.util.ResourceBundle;

import static client.scenes.MainCtrl.readConfigValue;

public class DebtElementCtrl {
    @FXML
    private Button inviteToPay;
    @FXML
    private Label sentSuccessful;
    @FXML
    private Label sentFailed;
    @FXML
    private Label invalidEmailWarning;
    private ServerUtils server;
    private MainCtrl mainCtrl;
    private Participant participant1;
    private Participant participant2;
    private double debt;
    private Event event;

    private String subText;

    @FXML
    private Button expandButton;

    @FXML
    private VBox expandedTextVBox;

    @FXML
    private Label extraTextLabel;

    @FXML
    private HBox root;

    @FXML
    private Button settleButton;


    @FXML
    private Label mainText;

    /**
     * Method called when this controller is first instantiated
     */
    @FXML
    public void initialize() {
        sentFailed.setVisible(false);
        sentSuccessful.setVisible(false);
        invalidEmailWarning.setVisible(false);
    }

    private ResourceBundle currentBundle;

    /**
     * @param bundle Bundle to take strings from
     *               This method instantiated or updates all variables of the controller
     */
    public void refresh(ResourceBundle bundle) {
        if (settleButton != null) settleButton.setText(bundle.getString("settleDebt"));
        if (server == null || mainCtrl == null) return;
        event = server.getEvent(mainCtrl.getEventCode());
//        server = new ServerUtils();
        if (participant1 == null
                || participant2 == null
                || participant1.getName() == null
                || participant2.getName() == null) {
            return;
        }

        setMainText(bundle);

        setExtraText(bundle);

        if (mainCtrl.isValidEmailCredentials &&
                Participant.isValidEmail(participant1.getEmail())) {

            invalidEmailWarning.setVisible(false);
        } else {
            inviteToPay.setDisable(true);
            inviteToPay.setStyle("-fx-opacity: 0.5;");
            invalidEmailWarning.setVisible(true);
        }
    }

    private void setMainText(ResourceBundle bundle) {
        StringBuilder sb = new StringBuilder();
        sb.append(participant1.getName());
        sb.append(" ");
        sb.append(bundle.getString("gives"));
        double openDebt = Math.round(debt * 100.0) / 100.0;
        sb.append(openDebt);
        sb.append("EUR ");
        sb.append(bundle.getString("to"));
        sb.append(participant2.getName());

        mainText.setText(sb.toString());
        extraTextLabel.setText(" ");
    }

    private void setExtraText(ResourceBundle bundle) {
        StringBuilder sb = new StringBuilder();

        if (participant2.getIban() != null) {
            sb.append(bundle.getString("bankInfo"));
            sb.append(" ");
            sb.append(participant2.getName());
            sb.append("\n");
            sb.append("IBAN: ");
            sb.append(participant2.getIban());
        }

        if (participant2.getBic() != null) {
            sb.append("\n");
            sb.append("Bic: ");
            sb.append(participant2.getBic());
        }


        if (participant1.getEmail() != null) {
            sb.append("\n");
            sb.append("E-mail: ");
            sb.append(participant2.getEmail());
        }

        extraTextLabel.setText(sb.toString());
        expandButton.setText(fromUnicode(0x25B8));
    }

    @FXML
    Expense settleDebt(ActionEvent actionEvent) {
        Event currentEvent = server.getEvent(mainCtrl.getEventCode());
        Expense transfer = new Expense(debt, participant1, new Date(), Arrays.asList(participant2), true);
        server.addExpense(mainCtrl.getEventCode(), transfer);
        remove();
        return transfer;
    }

    private void remove() {
        if (root == null) return;
        var parent = root.getParent();
        if (parent instanceof VBox vbox) {
            vbox.getChildren().remove(root);
        }
    }

    @FXML
    void expandElement(ActionEvent event) {
        expandedTextVBox.setVisible(!expandedTextVBox.isVisible());

        if (expandedTextVBox.isVisible()) {
            expandButton.setText(fromUnicode(0x25BE));
        } else {
            expandButton.setText(fromUnicode(0x25B8));
        }

        HBox parentContainer = root;

        if (expandedTextVBox.isVisible()) {
            parentContainer.setPrefHeight(140);
            expandedTextVBox.setPrefHeight(130);
            extraTextLabel.setPrefHeight(170);
        } else {
            parentContainer.setPrefHeight(40);
        }
    }

    private String fromUnicode(int unicode) {
        return new String(Character.toChars(unicode));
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

    public void setEvent(Event event) {
        this.event = event;
    }

    public void setServer(ServerUtils server) {
        this.server = server;
    }

    public void setMainCtrl(MainCtrl mainCtrl) {
        this.mainCtrl = mainCtrl;
    }

    public double getDebt() {
        return debt;
    }

    public void setDebt(double debt) {
        this.debt = debt;
    }

    /**
     * @param actionEvent This method sends an e-mail to the person that needs to pay debt.
     */
    public void inviteToPay(ActionEvent actionEvent) {
        String serverUrl = readConfigValue("splitty.server.url");

        double openDebts = Math.round(debt * 100.0) / 100.0;
        Email email = EmailBuilder.startingBlank()
                .from("OOPP-Team-60", "ooppteam60@gmail.com")
                .to(participant1.getName(), participant1.getEmail())
                .withSubject("Invitation to Pay")
                .withPlainText("Hello,\nYou have been invited to pay " + openDebts+"EUR" + " to " + participant2.getName()
                        + " for the expenses in the " + event.getEventName() + " event.\nIBAN of "
                        + participant2.getName() + ": " + participant2.getIban()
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
            sentFailed.setVisible(false);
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
            sentFailed.setVisible(true);
        }
    }

    public Label getMainText() {
        return mainText;
    }

    public void setMainText(Label mainText) {
        this.mainText = mainText;
    }
}
