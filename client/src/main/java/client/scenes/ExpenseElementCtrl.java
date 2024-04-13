package client.scenes;

import client.utils.ServerUtils;
import commons.Event;
import commons.Participant;
import commons.finance.CurrencyEnum;
import commons.finance.Expense;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Date;
import java.util.ResourceBundle;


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

    /**
     * Initializes the expenseElement controller class.
     */
    @FXML
    public void initialize(){
    }
    /**
     * Initializes the expenseElement controller class.
     */
    public void debtElementCtrl(){
    }
    /**
     * handle when edit is clicked
     */
    public void handleEdit(){
        eventCtrl.openEditExpensePage(expense);
    }
    /**
     * refresh the class
     * @param bundle the resource bundle
     */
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

    /**
     * set the text of the expense
     * @param bundle the resource bundle
     */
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

    /**
     * set the text of the transfer
     * @param bundle the resource bundle
     */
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
    /**
     * handle when settle debt is clicked
     * @param actionEvent the action event
     */
    @FXML
    void settleDebt(ActionEvent actionEvent) {
        Event currentEvent = server.getEvent(mainCtrl.getEventCode());
        Expense transfer =
                new Expense(debt, participant1, new Date(),Arrays.asList(participant2), true);
        server.addExpense(mainCtrl.getEventCode(), transfer);
        remove();
    }
    /**
     * handle when remove debt is clicked
     *
     */
    private void remove() {

        var parent = root.getParent();
        if (parent instanceof VBox vbox) {
            vbox.getChildren().remove(root);
        }
    }
    /**
     * handle when expand is clicked
     * @param event the action event
     */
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
    /**
     * convert unicode to string
     * @param unicode the unicode
     * @return the string
     */
    private String fromUnicode(int unicode) {
        return new String(Character.toChars(unicode));
    }

    /**
     * get the participant1
     * @return the participant1
     */
    public Participant getParticipant1() {
        return participant1;
    }
    /**
     * set the participant1
     * @param participant1 the participant1
     */
    public void setParticipant1(Participant participant1) {
        this.participant1 = participant1;
    }
    /**
     * get the participant2
     * @return the participant2
     */
    public Participant getParticipant2() {
        return participant2;
    }
    /**
     * set the participant2
     * @param participant2 the participant2
     */
    public void setParticipant2(Participant participant2) {
        this.participant2 = participant2;
    }
    /**
     * get the subText
     * @return the subText
     */
    public Button getExpandButton() {
        return expandButton;
    }
    /**
     * set the subText
     * @param expandButton the subText
     */
    public void setExpandButton(Button expandButton) {
        this.expandButton = expandButton;
    }
    /**
     * get the expandedTextVbox
     * @return the expandedTextVbox
     */
    public VBox getexpandedTextVbox() {
        return expandedTextVBox;
    }
    /**
     * set the expandedTextVbox
     * @param expandedTextVbox the expandedTextVbox
     */
    public void setExpandedTextVBox(VBox expandedTextVbox) {
        this.expandedTextVBox = expandedTextVbox;
    }
    /**
     * get the extraTextLabel
     * @return the extraTextLabel
     */
    public Label getExtraTextLabel() {
        return extraTextLabel;
    }
    /**
     * set the extraTextLabel
     * @param extraTextLabel the extraTextLabel
     */
    public void setExtraTextLabel(Label extraTextLabel) {
        this.extraTextLabel = extraTextLabel;
    }
    /**
     * get the icon1
     * @return the icon1
     */
    public ImageView getIcon1() {
        return icon1;
    }
    /**
     * set the icon1
     * @param icon1 the icon1
     */
    public void setIcon1(ImageView icon1) {
        this.icon1 = icon1;
    }
    /**
     * get the icon2
     * @return the icon2
     */
    public ImageView getIcon2() {
        return icon2;
    }
    /**
     * set the icon2
     * @param icon2 the icon2
     */
    public void setIcon2(ImageView icon2) {
        this.icon2 = icon2;
    }
    /**
     * get the root
     * @return the root
     */
    public HBox getRoot() {
        return root;
    }
    /**
     * set the root
     * @param root the root
     */
    public void setRoot(HBox root) {
        this.root = root;
    }
    /**
     * get the editButton
     * @return the editButton
     */
    public Button getEditButton() {
        return editButton;
    }
    /**
     * set the editButton
     * @param editButton the editButton
     */
    public void setEditButton(Button editButton) {
        this.editButton = editButton;
    }
    /**
     * get the mainText label
     * @return the mainText
     */
    public Label getTextLabel() {
        return mainText;
    }
    /**
     * set the mainText
     * @param labelText the mainText
     */
    public void setTextLabel(String labelText) {
        this.mainText = new Label(labelText);
    }
    /**
     * get the eventCtrl
     * @return the eventCtrl
     */
    public EventCtrl getEventCtrl() {
        return eventCtrl;
    }
    /**
     * set the eventCtrl
     * @param eventCtrl the eventCtrl
     */
    public void setEventCtrl(EventCtrl eventCtrl) {
        this.eventCtrl = eventCtrl;
    }
    /**
     * get the expense
     * @return the expense
     */
    public Expense getExpense() {
        return expense;
    }

    /**
     * set the expense
     * @param expense the expense
     */
    public void setExpense(Expense expense) {
        this.expense = expense;
    }

    /**
     * set the event
     * @param event the event
     */
    public void setEvent(Event event) {
        this.event = event;
    }

    /**
     * set the server
     * @param server the server
     */
    public void setServer(ServerUtils server) {
        this.server = server;
    }
    /**
     * set the mainCtrl
     * @param mainCtrl the mainCtrl
     */
    public void setMainCtrl(MainCtrl mainCtrl) {
        this.mainCtrl = mainCtrl;
    }
    /**
     * get the debt
     * @return the debt
     */
    public double getDebt() {
        return debt;
    }
    /**
     * set the debt
     * @param debt the debt
     */
    public void setDebt(double debt) {
        this.debt = debt;
    }
}
