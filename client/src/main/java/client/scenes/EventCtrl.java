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
import javafx.event.ActionEvent;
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

public class EventCtrl implements EventSetter{
    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);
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
    @Inject
    ServerUtils server;

    // Method to initialize the controller

    public void initializee() {
        // Retrieve participant names from the database
        this.participants = event.getParticipants();

        eventNameLabel.setText(event.getEventName());
        eventNameTextField.setText(event.getEventName());
        eventNameTextField.setVisible(false);
        editName.setVisible(false);

        filterAllExpenses();
        ObservableList<String> participantNames = FXCollections.observableArrayList();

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

        participantComboBox2.setOnAction(event -> handleEditParticipant());

        toggleExpenseFilter = new ToggleGroup();
        toggleExpense1.setToggleGroup(toggleExpenseFilter);
        toggleExpense2.setToggleGroup(toggleExpenseFilter);
        toggleExpense3.setToggleGroup(toggleExpenseFilter);

        toggleExpense1.setSelected(true);

        toggleExpense2.setDisable(true);
        toggleExpense3.setDisable(true);
    }

    private void updateExpensesChooseBox(String name) {
        toggleExpense2.setText("From " + name);
        toggleExpense2.setDisable(false);
        toggleExpense3.setText("Including " + name);
        toggleExpense3.setDisable(false);
    }

    private void updateExpensesListParticipant() {
        ObservableList<String> expenses = FXCollections.observableArrayList();

        List<Expense> participantExpenses = event.getExpensesFromParticipant(chosenParticipant);

        int participantsSize = event.getParticipants().size();
        boolean all;


        // Assuming Expense class has a method to get expense details as a string
        for (Expense expense : participantExpenses) {
            if (participantsSize != expense.getBeneficiaries().size() + 1) {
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
            expenses.add(expense.toString());
        }
        expenseListView.setItems(expenses);
    }

    @Override
    public void setEvent(Event updatedEvent) {
        this.event = updatedEvent;
    }

    @Override
    public void setEventName(String selectedEvent) {
        System.out.println(selectedEvent);
        this.eventName = selectedEvent;
    }

    @Override
    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
        System.out.println(eventCode);
    }

    @FXML
    private void handleBackToStartScreen() {
        handleButton("StartScreen.fxml", "Start Screen", StartScreenCtrl.class);
    }

    @FXML
    private void handleInvitation() {
        handleButton("Invite.fxml", "Invitation", InviteCtrl.class);
    }

    @FXML
    private void handleAddParticipant() {
        Stage stage = (Stage) backButton.getScene().getWindow();

        try {
            var screenRoot = FXML.load(ContactDetailsCtrl.class, "client", "scenes", "ContactDetails.fxml");

            ContactDetailsCtrl controller = screenRoot.getKey();

            controller.setEventCode(event.getInviteCode());
            controller.setEventName(event.getEventName());
            controller.setEvent(event);
            controller.setOrigin("Event");


            var screenScene = new Scene(screenRoot.getValue());
            screenScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());

            stage.setScene(screenScene);

            stage.setTitle("Edit Participant");

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @FXML
    private void handleEditParticipant() {
        Participant selectedParticipant = participants.get(participantComboBox2.getSelectionModel().getSelectedIndex());
        Stage stage = (Stage) backButton.getScene().getWindow();

        try {
            var screenRoot = FXML.load(ContactDetailsCtrl.class, "client", "scenes", "ContactDetails.fxml");

            ContactDetailsCtrl controller = screenRoot.getKey();

            controller.setEventCode(event.getInviteCode());
            controller.setEventName(event.getEventName());
            controller.setEvent(event);
            controller.setParticipantDetails(selectedParticipant);
            controller.setOrigin("Event");


            var screenScene = new Scene(screenRoot.getValue());
            screenScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());

            stage.setScene(screenScene);

            stage.setTitle("Edit Participant");

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAddExpense() {
        Stage stage = (Stage) backButton.getScene().getWindow();

        try {
            // Load the StartScreen page FXML file
            var addExpensePageRoot = FXML.load(AddExpenseCtrl.class, "client", "scenes", "AddExpense.fxml");

            // Get the controller instance from the loaded FXML file
            AddExpenseCtrl controller = (AddExpenseCtrl) addExpensePageRoot.getKey();

            // Pass the user input to the DetailOverview controller
            controller.setEventCode(event.getInviteCode());
            controller.setEventName(event.getEventName());
            controller.setEvent(event);
            controller.initializeExpense();


            // Create a new scene with the loaded root node
            var screenScene = new Scene(addExpensePageRoot.getValue());
            screenScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());

            // Set the new scene to the stage
            stage.setScene(screenScene);

            // Optionally, set the title of the stage
            stage.setTitle("Add Expense");

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleOpenDebts() {
//        handleButton("OpenDebts.fxml", "Open Debts", OpenDebtsCtrl.class);
        // Close the current window and return to the StartScreen
        Stage stage = (Stage) backButton.getScene().getWindow();

        try {
            // Load the StartScreen page FXML file
            var screenRoot = FXML.load(OpenDebtsCtrl.class, "client", "scenes", "OpenDebts.fxml");

            // Get the controller instance from the loaded FXML file
            OpenDebtsCtrl controller = screenRoot.getKey();

            // Pass the user input to the DetailOverview controller
            controller.setEventCode(event.getInviteCode());
            controller.setEventName(event.getEventName());
            controller.setEvent(event);
            controller.initializee();

            // Create a new scene with the loaded root node
            var screenScene = new Scene(screenRoot.getValue());
            screenScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());

            // Set the new scene to the stage
            stage.setScene(screenScene);

            // Optionally, set the title of the stage
            stage.setTitle("Open Debts");

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleButton(String file, String title, Class<? extends EventSetter> className) {
        Stage stage = (Stage) backButton.getScene().getWindow();

        try {
            var screenRoot = FXML.load(className, "client", "scenes", file);

            EventSetter controller = screenRoot.getKey();

            controller.setEventCode(event.getInviteCode());
            controller.setEventName(event.getEventName());
            controller.setEvent(event);


            var screenScene = new Scene(screenRoot.getValue());
            screenScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());

            stage.setScene(screenScene);

            stage.setTitle(title);

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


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