package client.scenes;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Event;
import commons.Participant;
import commons.finance.CurrencyEnum;
import commons.finance.Expense;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.control.Button;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

import static client.scenes.MainCtrl.convertToLocalDate;

public class EventCtrl {
    @FXML
    private Label inviteEmailSent;
    @FXML
    private Label inviteEmailFailed;

    /**
     * @param server   The Server object that is injected by guice
     * @param mainCtrl The Main controller that is injected by guicee
     */
    @Inject
    public EventCtrl(ServerUtils server, MainCtrl mainCtrl) {
        this.server = server;
        this.mainCtrl = mainCtrl;
    }

    private final ServerUtils server;
    private final MainCtrl mainCtrl;

    @FXML
    private ToggleButton toggleExpense1;
    @FXML
    private ToggleButton toggleExpense2;
    @FXML
    private ToggleButton toggleExpense3;
    @FXML
    private Button backButton;
    @FXML
    private ComboBox<String> participantComboBox;
    @FXML
    private ComboBox<String> participantComboBox2;
    @FXML
    private ScrollPane expenseScrollPane;
    @FXML
    private VBox scrollVbox;
    @FXML
    private Button sendInviteButton;
    @FXML
    private Button addExpenseButton;
    @FXML
    private Button addParticipantButton;
    @FXML
    private Button settleDebtsButton;
    @FXML
    private Button statisticsButton;
    @FXML
    private Text expenses;
    @FXML
    private Text totalExpenses;
    @FXML
    private Text participant;

    private String eventName;
    private Event event;
    private String eventCode;
    private List<Participant> participants;
    private ToggleGroup toggleExpenseFilter;
    private String chosenParticipant;
    private int expenseListFilter;
    //0 indicates all expenses 1-> including a participant 2->from a Participant

    private List<Expense> shownExpenses;

    @FXML
    private TextField eventNameTextField;
    @FXML
    private Button editName;
    @FXML
    private Label eventNameLabel;
    @FXML
    private Label sumExpenseLabel;
    @FXML
    private Button editText;
    private ObservableList<String> participantNames = FXCollections.observableArrayList();


    private ResourceBundle bundle =
            ResourceBundle.getBundle("bundles.language", Locale.getDefault());


    /**
     * Method that is called when the controller is initialized,
     * it creates and updates the class' fields.
     */
   public void initialize(){
        server.registerExpenseUpdates("/topic/expenses", Expense.class, x ->{
            Platform.runLater(() -> {
                Event event2 = server.getEvent(mainCtrl.getEventCode());
                if(event.getExpenses().contains(x) || event2.getExpenses().contains(x)){
                    refresh();
                }
            });
        });

        participantComboBox2.setOnAction(this::handleEditParticipant);

        inviteEmailFailed.setVisible(false);
        inviteEmailSent.setVisible(false);

        participantComboBox.setOnKeyPressed(event -> {
            if (event.getCode().equals(KeyCode.ENTER)) {
                participantComboBox.show();
            } else if (event.getCode().equals(KeyCode.Q)) {

                participantComboBox.hide();
            }
        });

        participantComboBox2.setOnKeyPressed(event -> {
            if (event.getCode().equals(KeyCode.ENTER)) {
                participantComboBox2.show();
            } else if (event.getCode().equals(KeyCode.Q)) {

                participantComboBox2.hide();
            }
        });
    }
//        expenseListView.setOnKeyPressed(event -> {
//            if(event.getCode().equals(KeyCode.ENTER)){
//
//            }
//        });
//
//        //double click in the listview will open the edit page
//        expenseListView.setOnMouseClicked(event -> {
//            if (event.getClickCount() == 2) {
//                String selectedExpenseString =
//                expenseListView.getSelectionModel().getSelectedItem();
//                if (selectedExpenseString != null) {
//                    openEditExpensePage();
//                }
//            }
//        });
//
//        expenseListView.setOnKeyPressed(event ->{
//            if(event.getCode().equals(KeyCode.ENTER)){
//                String selectedExpenseString =
//                expenseListView.getSelectionModel().getSelectedItem();
//                if (selectedExpenseString != null) {
//                    openEditExpensePage();
//                }
//            }
//        });


    /**
     * Shows the 'email sent' text for 2.5 seconds.
     */
    public void emailSentSuccesful() {
        inviteEmailSent.setVisible(true);
        Thread timerThread = new Thread(() -> {
            try {
                Thread.sleep(2500); //Wait for 2.5 sec
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            inviteEmailSent.setVisible(false);
        });
        timerThread.start();
    }

    /**
     * Shows the 'email failed' text for 2.5 seconds
     */
    public void emailSentFailed() {
        inviteEmailFailed.setVisible(true);
        Thread timerThread = new Thread(() -> {
            try {
                Thread.sleep(2500); //Wait for 2.5 sec
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            inviteEmailFailed.setVisible(false);
        });
        timerThread.start();
    }

    /**
     * @param rb Resource bundle to take strings from.
     */
    public void updateLanguage(ResourceBundle rb) {
        bundle = rb;
        backButton.setText(bundle.getString("backToStartScreenButton"));
        participant.setText(bundle.getString("participantsText"));
        sendInviteButton.setText(bundle.getString("sendInvitesButtonEvent"));
        expenses.setText(bundle.getString("expensesText"));
        totalExpenses.setText(bundle.getString("totalExpenseText"));
        addExpenseButton.setText(bundle.getString("addExpenseButton"));
        // Similarly, update the text for other UI elements

        // Update the text field prompt text directly
        eventNameTextField.setPromptText(bundle.getString("initialEventNameTextField"));

        // Update the button text directly
        editName.setText(bundle.getString("confirmButtonText"));
        editText.setText(bundle.getString("edit"));
        settleDebtsButton.setText(bundle.getString("settleDebtsButton"));
        addParticipantButton.setText(bundle.getString("addParticipantButton"));
        statisticsButton.setText(bundle.getString("statisticsText"));

        // Update the toggle buttons text directly
        toggleExpense1.setText(bundle.getString("allToggleButton"));
        toggleExpense2.setText(bundle.getString("fromToggleButton"));
        toggleExpense3.setText(bundle.getString("includingToggleButton"));

        // Update the label text directly
        eventNameLabel.setText(bundle.getString("label"));
    }

    /**
     * Refreshes the controller to set all fields and lists to the correct values
     */
    public void refresh() {
        this.event = server.getEvent(mainCtrl.getEventCode());
        this.participants = event.getParticipants();
        eventNameLabel.setText(event.getEventName());
        CurrencyEnum cur = CurrencyEnum.valueOf(server.getConfig().getCurrency());
        double rate = 1;
        if (cur.equals(CurrencyEnum.USD)) {
            rate = 1 / server.uSDToEUR();
        } else if (cur.equals(CurrencyEnum.CHF)) {
            rate = 1 / server.cHFToEUR();
        }
        double totalExpense = calculateTotalExpense();
        totalExpense = Math.round(totalExpense * 100.0) / 100.0;
        sumExpenseLabel.setText(Double.toString(totalExpense) + " " + cur.toString());
        eventNameTextField.setText(event.getEventName());
        eventNameTextField.setVisible(false);
        editName.setVisible(false);

        filterAllExpenses();
        participantComboBox2.getItems().clear();

        for (Participant participant : participants) {
            participantNames.add(participant.getName());
        }
        // Populate the ListView with participant names
        participantComboBox.setItems(participantNames);
        participantComboBox2.setItems(participantNames);
        participantComboBox.getSelectionModel().selectedItemProperty()
                .addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observable,
                                String oldValue, String name) {
                // updates the list if all button is not selected
                chosenParticipant = name;
                if (expenseListFilter != 0) updateExpensesListParticipant();
                updateExpensesChooseBox(name);

            }
        });

        toggleExpenseFilter = new ToggleGroup();
        toggleExpense1.setToggleGroup(toggleExpenseFilter);
        toggleExpense2.setToggleGroup(toggleExpenseFilter);
        toggleExpense3.setToggleGroup(toggleExpenseFilter);
        toggleExpense1.setSelected(true);
        toggleExpense2.setDisable(true);
        toggleExpense3.setDisable(true);
        shownExpenses = event.getExpenses();
        updateExpensesScrollPane();
    }

    /**
     * @return Calculate the total cost of expenses with currency adjustment
     */
    public double calculateTotalExpense() {
        double totalExpense = 0;
        for (Expense expense : event.getExpenses()) {
            Date date = expense.getDate();
            LocalDate localDate = convertToLocalDate(date);
            CurrencyEnum cur = CurrencyEnum.valueOf(server.getConfig().getCurrency());
            double rate = 1;
            if(cur.equals(CurrencyEnum.USD)) {
                rate = 1/server.uSDtoEURbyDate(localDate.toString());
            }else if(cur.equals(CurrencyEnum.CHF)){
                rate = 1/server.cHFtoEURbyDate(localDate.toString());
            }
            totalExpense += expense.getEuroCents() * rate;
        }
        return totalExpense;
    }

    //    @FXML
    private void handleEditParticipant(javafx.event.Event fxEvent) {
        System.out.println(fxEvent);
        int selectedIndex = participantComboBox2.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0 && selectedIndex < participants.size()) {
            Participant selectedParticipant = participants.get(selectedIndex);

            ContactDetailsCtrl contactDetailsCtrl = mainCtrl.getContactDetailsCtrl();

            contactDetailsCtrl.setEventName(event.getEventName());
            contactDetailsCtrl.setEvent(event);
            contactDetailsCtrl.setParticipantDetails(selectedParticipant);
            contactDetailsCtrl.setOrigin("Event");
            contactDetailsCtrl.setEdit(true);
            contactDetailsCtrl.setParticipant(selectedParticipant);
//            contactDetailsCtrl.refresh();
            mainCtrl.showContactDetailsScreen();
        } else {
            // Handle the case where no item is selected or the selected index is out of bounds
            // You can show a message or handle it in another appropriate way
            return;
        }
    }

    private void updateExpensesChooseBox(String name) {
        if (name == null) name = "..";
        toggleExpense2.setText(bundle.getString("from") + name);
        toggleExpense2.setDisable(false);
        toggleExpense3.setText(bundle.getString("including") + name);
        toggleExpense3.setDisable(false);
    }

    /**
     * Updates the shown expenses in the scrollpane
     */
    public void updateExpensesScrollPane() {
        scrollVbox.getChildren().clear();
        event = server.getEvent(mainCtrl.getEventCode());
        if (event == null || event.getExpenses() == null) return;

        for (Expense e : shownExpenses) {
            addExpenseToScrollpane(e);
        }
    }

    /**
     * @param expense expense from which to create an expense element
     */
    public void addExpenseToScrollpane(Expense expense) {
        FXMLLoader loader =
                new FXMLLoader(getClass()
                        .getResource("/client/scenes/ExpenseElement.fxml"), bundle);
        Parent debtElementRoot;

        try {
            debtElementRoot = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        ExpenseElementCtrl controller = loader.getController();
        controller.setExpense(expense);
        controller.setEventCtrl(this);
        controller.setServer(server);
        controller.setMainCtrl(mainCtrl);
        controller.refresh(bundle);
        scrollVbox.getChildren().add(debtElementRoot);
    }

    private void updateExpensesListParticipant() {
        ObservableList<String> expenses = FXCollections.observableArrayList();
        List<Expense> participantExpenses;

        if (expenseListFilter == 1) {
            shownExpenses = event.getExpensesIncludingParticipant(chosenParticipant);
        } else {
            shownExpenses = event.getExpensesFromParticipant(chosenParticipant);
        }
        updateExpensesScrollPane();
        int participantsSize = event.getParticipants().size();
        boolean all;

        // Assuming Expense class has a method to get expense details as a string
        for (Expense expense : shownExpenses) {
            if (participantsSize == expense.getBeneficiaries().size()) {
                all = true;
            } else {
                all = false;
            }


            CurrencyEnum cur = CurrencyEnum.valueOf(server.getConfig().getCurrency());
            double rate = 1;
            Date date = expense.getDate();
            LocalDate localDate = convertToLocalDate(date);
            if(cur.equals(CurrencyEnum.USD)) {
                rate = 1/server.uSDtoEURbyDate(localDate.toString());
            }else if(cur.equals(CurrencyEnum.CHF)){
                rate = 1/server.cHFtoEURbyDate(localDate.toString());
            }
            String curSymbol = "€";
            if (cur.equals(CurrencyEnum.USD)) {
                curSymbol = "$";
            } else if (cur.equals(CurrencyEnum.CHF)) {
                curSymbol = "ƒ";
            }
            expenses.add(expense.listExpense(all, bundle, rate, curSymbol));
        }

//        expenseListView.setItems(expenses);
    }

    private void updateExpensesListAll() {
        ObservableList<String> expenses = FXCollections.observableArrayList();
        shownExpenses = event.getExpenses();
        updateExpensesScrollPane();
        for (Expense expense : event.getExpenses()) {
            boolean isAll = event.getParticipants().size() == expense.getBeneficiaries().size();

            CurrencyEnum cur = CurrencyEnum.valueOf(server.getConfig().getCurrency());
            double rate = 1;
            Date date = expense.getDate();
            LocalDate localDate = convertToLocalDate(date);
            if(cur.equals(CurrencyEnum.USD)) {
                rate = 1/server.uSDtoEURbyDate(localDate.toString());
            }else if(cur.equals(CurrencyEnum.CHF)){
                rate = 1/server.cHFtoEURbyDate(localDate.toString());
            }
            String curSymbol = "€";
            if (cur.equals(CurrencyEnum.USD)) {
                curSymbol = "$";
            } else if (cur.equals(CurrencyEnum.CHF)) {
                curSymbol = "₣";
            }
            expenses.add(expense.listExpense(isAll, bundle, rate, curSymbol));
        }
//        expenseListView.setItems(expenses);
    }


    @FXML
    private void handleBackToStartScreen() {
        mainCtrl.showStartScreen();
    }

    @FXML
    private void handleInvitation() {
        mainCtrl.showInviteScreen();
    }

    /**
     * Go to the contact details screen, without an existing participant.
     */
    @FXML
    public void handleAddParticipant() {
        ContactDetailsCtrl contactDetailsCtrl = mainCtrl.getContactDetailsCtrl();
        contactDetailsCtrl.refresh();
        contactDetailsCtrl.setEvent(event);
        contactDetailsCtrl.setEventCode(event.getInviteCode());
        mainCtrl.showContactDetailsScreen();
    }

    /**
     * Navigate to the expense screen with the context of adding one.
     */
    @FXML
    public void handleAddExpense() {
        mainCtrl.showAddExpenseScreen();
    }

    @FXML
    private void handleOpenDebts() {
        mainCtrl.showOpenDebtsScreen();
    }

    /**
     * Sets the expense filter to all
     */
    public void filterAllExpenses() {
        expenseListFilter = 0;
        updateExpensesListAll();
    }

    /**
     * Sets the expense filter to including
     */
    public void filterIncludingExpenses() {
        expenseListFilter = 1;
        updateExpensesListParticipant();
    }

    /**
     * Sets the expense filter to from
     */
    public void filterFromExpenses() {
        expenseListFilter = 2;
        updateExpensesListParticipant();
    }

    /**
     * Sets the new event name and changes the ui back
     */
    public void handleEditEventName() {
        String newName = eventNameTextField.getText();
        event.setEventName(newName);
        server.updateEvent(event.getInviteCode(), event);
//        Stage stage = (Stage) backButton.getScene().getWindow();
//        stage.setTitle(newName);
        eventNameLabel.setText(newName);
        eventNameLabel.setVisible(true);
        editText.setVisible(true);
        eventNameTextField.setVisible(false);
        editName.setVisible(false);
    }

    /**
     * Show the buttons and textfield for editing the event name
     */
    public void handeEditText() {
        eventNameLabel.setVisible(false);
        editText.setVisible(false);
        eventNameTextField.setVisible(true);
        editName.setVisible(true);
    }

    /**
     * @param selectedExpense the expense to edit
     */
    public void openEditExpensePage(Expense selectedExpense) {
        ExpenseCtrl expenseCtrl = mainCtrl.getEditExpenseCtrl();

        expenseCtrl.setEvent(event);
        expenseCtrl.setExpenseDetails(selectedExpense);
        expenseCtrl.setOrigin("Event");
        expenseCtrl.setExpense(selectedExpense);
        mainCtrl.showEditExpenseScreen();

    }

    /**
     * Navigates to the statistics screen
     */
    public void handleOpenStatistics() {
        mainCtrl.showPieChartScreen();
    }
}