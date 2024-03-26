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
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;

import javax.swing.text.Element;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static com.google.inject.Guice.createInjector;

public class EventCtrl {
    @Inject
    public EventCtrl(ServerUtils server, MainCtrl mainCtrl) {
        this.server = server;
        this.mainCtrl = mainCtrl;
    }

    private final ServerUtils server;
    private final MainCtrl mainCtrl;

    @FXML
    public ToggleButton toggleExpense1;
    @FXML
    public ToggleButton toggleExpense2;
    @FXML
    public ToggleButton toggleExpense3;
    @FXML
    private Button backButton;
    @FXML
    private ComboBox<String> participantComboBox;
    @FXML
    private ComboBox<String> participantComboBox2;
    @FXML
    private ListView<String> expenseListView;
    private String eventName;
    private Event event;
    private String eventCode;
    private List<Participant> participants;
    private ToggleGroup toggleExpenseFilter;
    private String chosenParticipant;
    private int expenseListFilter;//0 indicates all expenses 1-> including a participant 2->from a Participant

    @FXML
    private TextField eventNameTextField;
    @FXML
    private Button editName;
    @FXML
    private Label eventNameLabel;
    @FXML
    private Button editText;
    ObservableList<String> participantNames = FXCollections.observableArrayList();


    public void initialize(){
        participantComboBox2.setOnAction(this::handleEditParticipant);
    }
    public void refresh() {
        this.event = server.getEvent(mainCtrl.getEventCode());

        // Retrieve participant names from the database

        this.participants = event.getParticipants();

        eventNameLabel.setText(event.getEventName());
        eventNameTextField.setText(event.getEventName());
        eventNameTextField.setVisible(false);
        editName.setVisible(false);

        filterAllExpenses();

        participantComboBox2.getItems().clear();

        for (Participant participant : participants){
            participantNames.add(participant.getName());
        }
        // Populate the ListView with participant names
        participantComboBox.setItems(participantNames);
        participantComboBox2.setItems(participantNames);

        participantComboBox.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String name) {
                // updates the list if all button is not selected
                chosenParticipant = name;
                if(expenseListFilter != 0) updateExpensesListParticipant();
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
            contactDetailsCtrl.participant = selectedParticipant;
//            contactDetailsCtrl.refresh();
            mainCtrl.showContactDetailsScreen();
        } else {
            // Handle the case where no item is selected or the selected index is out of bounds
            // You can show a message or handle it in another appropriate way
            return;
        }
    }
    private void updateExpensesChooseBox(String name) {
        toggleExpense2.setText("From " + name);
        toggleExpense2.setDisable(false);
        toggleExpense3.setText("Including " + name);
        toggleExpense3.setDisable(false);
    }

    private void updateExpensesListParticipant() {
        ObservableList<String> expenses = FXCollections.observableArrayList();
        List<Expense> participantExpenses;

        if(expenseListFilter == 1) {
            participantExpenses = event.getExpensesIncludingParticipant(chosenParticipant);
        } else {
            participantExpenses = event.getExpensesFromParticipant(chosenParticipant);
        }

        int participantsSize = event.getParticipants().size();
        boolean all;

        // Assuming Expense class has a method to get expense details as a string
        for (Expense expense : participantExpenses) {
            if (participantsSize == expense.getBeneficiaries().size()) {
                all = true;
            } else {
                all = false;
            }

            //For converting the amount in DB to the currency the user chose(for the expenses displayed in the list)
            //is not good in this method, should be moved
//            CurrencyEnum cur = CurrencyEnum.USD;
//            LocalDate expenseDate = expense.getDate();
//            String date = expenseDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
//            double money = expense.getEuroCents();
//            double c = server.USDtoEURbyDate(date);
//            if(cur.equals(CurrencyEnum.USD)){
//                money = money/server.USDtoEURbyDate(date);
//            }else if(cur.equals(CurrencyEnum.CHF)){
//                money = money/server.CHFtoEURbyDate(date);
//            }
//            money = Math.round(money * 100.0) / 100.0;
//            expense.setEuroCents(money);

            expenses.add(expense.listExpense(all));
        }

        expenseListView.setItems(expenses);
    }

    private void updateExpensesListAll() {
        ObservableList<String> expenses = FXCollections.observableArrayList();
        for (Expense expense : event.getExpenses()) {
            boolean isAll = event.getParticipants().size() == expense.getBeneficiaries().size();
            expenses.add(expense.listExpense(isAll));
        }
        expenseListView.setItems(expenses);
    }



    @FXML
    private void handleBackToStartScreen() {
        mainCtrl.showStartScreen();
    }

    @FXML
    private void handleInvitation() {
        mainCtrl.showInviteScreen();
    }

    @FXML
    private void handleAddParticipant() {
        mainCtrl.getContactDetailsCtrl().refresh();
        mainCtrl.showContactDetailsScreen();
    }

    @FXML
    private void handleAddExpense() {
        mainCtrl.showAddExpenseScreen();
    }

    @FXML
    private void handleOpenDebts() {
        mainCtrl.showOpenDebtsScreen();
    }

//    private void handleButton(String file, String title, Class<? extends EventSetter> className) {
//        Stage stage = (Stage) backButton.getScene().getWindow();
//
//        try {
//            var screenRoot = FXML.load(className, "client", "scenes", file);
//
//            EventSetter controller = screenRoot.getKey();
//
//            controller.setEventCode(event.getInviteCode());
//            controller.setEventName(event.getEventName());
//            controller.setEvent(event);
//
//
//            var screenScene = new Scene(screenRoot.getValue());
//            screenScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());
//
//            stage.setScene(screenScene);
//
//            stage.setTitle(title);
//
//            // Show the stage
//            stage.show();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }


    public void filterAllExpenses() {
        expenseListFilter = 0;
        updateExpensesListAll();
    }

    public void filterIncludingExpenses() {
        expenseListFilter = 1;
        updateExpensesListParticipant();
    }

    public void filterFromExpenses() {
        expenseListFilter = 2;
        updateExpensesListParticipant();
    }

    public void handleEditEventName(){
        String newName = eventNameTextField.getText();
        event.setEventName(newName);
        server.updateEvent(event.getInviteCode(), event);
        Stage stage = (Stage) backButton.getScene().getWindow();
        stage.setTitle(newName);
        eventNameLabel.setText(newName);
        eventNameLabel.setVisible(true);
        editText.setVisible(true);
        eventNameTextField.setVisible(false);
        editName.setVisible(false);
    }

    public void handeEditText() {
        eventNameLabel.setVisible(false);
        editText.setVisible(false);
        eventNameTextField.setVisible(true);
        editName.setVisible(true);
    }
}