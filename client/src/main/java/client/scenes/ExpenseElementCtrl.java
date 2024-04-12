package client.scenes;

import client.MyFXML;
import client.MyModule;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import com.google.inject.Injector;
import commons.Event;
import commons.Participant;
import commons.finance.CurrencyEnum;
import commons.finance.Expense;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;

import static com.google.inject.Guice.createInjector;

public class ExpenseElementCtrl {
//    @Inject
//    public DebtElementCtrl(ServerUtils server, MainCtrl mainCtrl) {
//        this.server = server;
//        this.mainCtrl = mainCtrl;
//    }

    private ServerUtils server;
    private MainCtrl mainCtrl;
    private EventCtrl eventCtrl;
    private Participant participant1;
    private Participant participant2;
    private Expense expense;
    private Event event;
    private double debt;

    private String subText;

    @FXML
    private Button expandButton;

    @FXML
    private VBox expandedTextVBox;

    @FXML
    private Label extraTextLabel;

    @FXML
    private ImageView icon1;

    @FXML
    private ImageView icon2;

    @FXML
    private HBox root;

    @FXML
    private Button editButton;

    @FXML
    private Label mainText;

    @FXML
    public void initialize(){
    }
    ResourceBundle currentBundle;
    public void DebtElementCtrl(){
    }
    public void handleEdit(){
        eventCtrl.openEditExpensePage(expense);
    }

    public void refresh(ResourceBundle bundle) {
        if (editButton != null) editButton.setText(bundle.getString("edit"));
        if (server == null || mainCtrl == null) return;
        event = server.getEvent(mainCtrl.getEventCode());
//        server = new ServerUtils();
        if (expense == null || eventCtrl == null) return;
        if (expense.isTransfer()) {
            setTransferText(bundle);
        } else {
            setExpenseText(bundle);
        }
        expandButton.setText(fromUnicode(0x25B8));

    }

    public void setExpenseText(ResourceBundle bundle) {
        Participant payer = expense.getPayer();
        double amount = expense.getEuroCents();
        var category = expense.getCategory();
        StringBuilder sb = new StringBuilder();
        sb.append(payer.getName());
        sb.append(" ");
        sb.append(bundle.getString("paid"));
        sb.append(amount);
        CurrencyEnum cur = CurrencyEnum.valueOf(server.getConfig().getCurrency());
        sb.append(cur.toString());
        sb.append(" ");
        sb.append(bundle.getString("for"));
        sb.append(category);

        mainText.setText(sb.toString());
        extraTextLabel.setText(" ");

        sb = new StringBuilder();

        boolean all = false;
        int participantsSize = event.getParticipants().size();
        if (participantsSize == expense.getBeneficiaries().size()) {
            all = true;
        } else {
            all = false;
        }
        sb.append(bundle.getString("beneficiaries"));
        if(all){
            sb.append(bundle.getString("all"));
        }else{
            for (Participant participant : expense.getBeneficiaries()) {
                sb.append(participant.getName());
                sb.append("; ");
            }
        }
        if(expense.getDescription() != null && !expense.getDescription().equals(""))
        {
            sb.append("\n");
            sb.append(bundle.getString("description"));
            sb.append(expense.getDescription());
        }
        sb.append("\n");
        sb.append(bundle.getString("date"));
        sb.append(expense.getDate().toString());

        extraTextLabel.setText(sb.toString());
    }

    public void setTransferText(ResourceBundle bundle) {
        Participant payer = expense.getPayer();
        Participant beneficiary = expense.getBeneficiaries().get(0);
        double amount = expense.getEuroCents();
        var category = expense.getCategory();

        StringBuilder sb = new StringBuilder();
        sb.append(payer.getName());
        sb.append(" ");
        sb.append(bundle.getString("transferred"));
        sb.append(amount);
        CurrencyEnum cur = CurrencyEnum.valueOf(server.getConfig().getCurrency());
        sb.append(cur.toString());
        sb.append(" ");
        sb.append(bundle.getString("to"));
        sb.append(beneficiary.getName());

        mainText.setText(sb.toString());
        extraTextLabel.setText(" ");

        sb = new StringBuilder();

        boolean all = false;
        int participantsSize = event.getParticipants().size();
        if (participantsSize == expense.getBeneficiaries().size()) {
            all = true;
        } else {
            all = false;
        }

        if (expense.getDescription() != null) {
            if(all){
                sb.append(bundle.getString("all"));
            }else{
                for (Participant participant : expense.getBeneficiaries()) {
                    sb.append(participant.getName());
                    sb.append(", ");
                }
            }
            sb.append("\n");
            sb.append(expense.getDescription());
            sb.append("\n");
            sb.append(expense.getDate().toString());
        }

        extraTextLabel.setText(sb.toString());
    }
    @FXML
    void settleDebt(ActionEvent actionEvent) {
        Event currentEvent = server.getEvent(mainCtrl.getEventCode());
        Expense transfer = new Expense(debt, participant1, LocalDate.now(),Arrays.asList(participant2), true);
        server.addExpense(mainCtrl.getEventCode(), transfer);
        remove();
    }

    private void remove() {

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
            parentContainer.setPrefHeight(100);
            expandedTextVBox.setPrefHeight(85);
            extraTextLabel.setPrefHeight(100);
        } else {
            parentContainer.setPrefHeight(40);
        }
    }

    private String fromUnicode(int unicode) {
        return new String(Character.toChars(unicode));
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

    public VBox getexpandedTextVbox() {
        return expandedTextVBox;
    }

    public void setExpandedTextVBox(VBox expandedTextVbox) {
        this.expandedTextVBox = expandedTextVbox;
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

    public Button getEditButton() {
        return editButton;
    }

    public void setEditButton(Button editButton) {
        this.editButton = editButton;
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
    public EventCtrl getEventCtrl() {
        return eventCtrl;
    }

    public void setEventCtrl(EventCtrl eventCtrl) {
        this.eventCtrl = eventCtrl;
    }
    public Expense getExpense() {
        return expense;
    }

    public void setExpense(Expense expense) {
        this.expense = expense;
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
}
