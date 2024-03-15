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
import commons.finance.Money;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;

import javafx.event.ActionEvent;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.google.inject.Guice.createInjector;

public class AddExpenseCtrl implements EventSetter{
    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);

    @FXML
    private ChoiceBox<String> payerChoiceBox;

    @FXML
    private TextField expenseNameTextField;

    @FXML
    private TextField amountTextField;
    @FXML
    private ChoiceBox<String> currencyChoiceBox;

    @FXML
    private DatePicker dateDatePicker;
    @FXML
    private RadioButton everyoneRadioButton, beneficiaryRadioButton;
    @FXML
    private ToggleGroup expenseSplit;
    @FXML
    private ListView<String> beneficiaryListView;

    @FXML
    private TextField expenseTypeTextField;
    @FXML
    private ListView<String> expenseTypeListView;

    @FXML
    private Button expenseTypeButton;

    @FXML
    private Button addExpenseButton;

    @FXML
    private Button cancelButton;
    private Event event;
    private String eventCode;
    private String eventName;
    private List<Participant> participantsList;
    private List<Participant> beneficiaries;

    @Inject
    ServerUtils server;

    @Override
    public void setEvent(Event event) {
        this.event = event;
        // You can use this.userInput to access the user input in other methods of this controller
        System.out.println(event);
    }
    @Override
    public void setEventName(String userInput) {
        this.eventName = userInput;
        // You can use this.userInput to access the user input in other methods of this controller
        System.out.println(eventName);
    }
    @Override
    public void setEventCode(String userInput) {
        this.eventCode = userInput;
        // You can use this.userInput to access the user input in other methods of this controller
        System.out.println(eventCode);
    }

    public void initializeExpense() {
        this.participantsList = event.getParticipants();
        List<String> payerList = new ArrayList<>();
        for(Participant participant: participantsList){
            payerList.add(participant.getName());
        }
        List<String> currencyList = new ArrayList<String>() {
            {
                add("EUR");
                add("USD");
                add("GBP");
            }};

        List<String> expenseTypeList = new ArrayList<String>() {
            {
                add("Drinks");
                add("Travel");
                add("Food");
            }};


        payerChoiceBox.getItems().addAll(payerList);
//        payerChoiceBox.setOnAction(this::getPayer);

//        gets all currencies into the options of currencyChoiceBox
        currencyChoiceBox.getItems().addAll(currencyList);
//        currencyChoiceBox.setOnAction(this::getCurrency);

//        Adds all participants of event to the list of beneficiaries
        beneficiaryListView.getItems().addAll(payerList);
//        Sets selection mode of BeneficiaryList to MULTIPLE, use CTRL click
        beneficiaryListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
//        Make beneficiaryList Hidden by default
        beneficiaryListView.setVisible(false);

        expenseTypeListView.getItems().addAll(expenseTypeList);
        expenseTypeListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        expenseTypeListView.setVisible(false);

//        Lists the selected indices of BeneficiaryListView and ExpenseTypeList whenever addExpenseButton is pressed

    }

    public void getPayer(ActionEvent e) {
        String payer = payerChoiceBox.getValue();
        System.out.println(payer);
    }

    public void getExpenseName(ActionEvent e) {
        String expenseName = expenseNameTextField.getText();
        System.out.println(expenseName);
    }

    public void getCurrency(ActionEvent e) {
        String currency = currencyChoiceBox.getValue();
        System.out.print(currency);
    }

    public void getAmount(ActionEvent e) {
        String amount = amountTextField.getText();
        System.out.println(amount);
    }

    public void getDate(ActionEvent e) {
        LocalDate expenseDate = dateDatePicker.getValue();
        String formattedDate = expenseDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        System.out.println(formattedDate);
    }

    public void splitType (ActionEvent e) {
        boolean equalSplit;
        if(everyoneRadioButton.isSelected()) {
            equalSplit = true;
            beneficiaryListView.setVisible(false);
        }
        if(beneficiaryRadioButton.isSelected()) {
            equalSplit = false;
            beneficiaryListView.setVisible(true);

        }
    }

    public void addExpenseType(ActionEvent e) {
        expenseTypeListView.setVisible(true);
    }

//    public void hideExpenseTypeList(ActionEvent e) {
//        expenseTypeListView.setVisible(false);
//    }

    /**
     * @param e
     * Used to retrieve all info from the added expense.
     */
    public void handleAddExpenseButton (ActionEvent e) throws NullPointerException {
        String payer = payerChoiceBox.getValue();
        String expenseName = expenseNameTextField.getText();
        double amount = Double.parseDouble(amountTextField.getText());
        CurrencyEnum currency = CurrencyEnum.valueOf(currencyChoiceBox.getValue());
        LocalDate expenseDate = dateDatePicker.getValue();
        String formattedDate = expenseDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        ObservableList<Integer> selectedBeneficiaries = beneficiaryListView.getSelectionModel().getSelectedIndices();
        ObservableList<Integer> selectedTypes = expenseTypeListView.getSelectionModel().getSelectedIndices();

        Participant payerParticipant = participantsList.get(payerChoiceBox.getSelectionModel().getSelectedIndex());

        Money money = new Money(amount, currency);

        if (payer.isEmpty() || expenseName.isEmpty() || amountTextField.getText().isEmpty() || currencyChoiceBox.getValue().isEmpty() || formattedDate.isEmpty() ||
               !everyoneRadioButton.isSelected() && !beneficiaryRadioButton.isSelected()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Empty Field");
            alert.setContentText("All fields are required");
            alert.showAndWait();
        } else {
            if(server.getEvent(eventCode) == null) {
                server.addEvent(event);
            }
            eventCode = event.getInviteCode();
            Expense expense = new Expense(money, payerParticipant, expenseDate, participantsList);
//            ServerUtils.addExpense(eventCode, expense);
            Event updatedEvent = server.getEvent(eventCode);
            updatedEvent.addExpense(expense);
            server.updateEvent(event.getInviteCode(), updatedEvent);
            this.event = server.getEvent(eventCode);

            handleBackToEventPageExpense();
        }

        System.out.println("beneficiaries:");
        for(Object o: selectedBeneficiaries){
            System.out.println(o);
        }
        System.out.println("types:");
        for(Object o: selectedTypes){
            System.out.println(o);
        }
        System.out.println(payer);
        System.out.println(expenseName);
        System.out.print(amount);
        System.out.println(currency);
        System.out.println(formattedDate);
//        Expense expense = new Expense(money, payerParticipant, expenseDate, participantsList);
//        System.out.println(expense.toString());
    }


        @FXML
        private void handleBackToEventPageExpense() {
            // Close the current window and return to the StartScreen
            Stage stage = (Stage) cancelButton.getScene().getWindow();

            try {
                // Load the StartScreen page FXML file
                var screenRoot = FXML.load(EventCtrl.class, "client", "scenes", "Event.fxml");

                EventCtrl eventPageController = (EventCtrl) screenRoot.getKey();

                // Pass information about the selected event to the Event page controller
                eventPageController.setEventName(eventName);
                eventPageController.setEvent(event);
                eventPageController.setEventCode(eventCode);
                eventPageController.initializee();

                // Create a new scene with the loaded root node
                var screenScene = new Scene(screenRoot.getValue());
                screenScene.getStylesheets().add(EventCtrl.class.getResource("AppStyleSheet.css").toExternalForm());

                // Set the new scene to the stage
                stage.setScene(screenScene);

                // Optionally, set the title of the stage
                stage.setTitle(eventName);

                // Show the stage
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
}




