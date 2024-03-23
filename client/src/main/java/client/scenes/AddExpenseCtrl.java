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
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static com.google.inject.Guice.createInjector;

public class AddExpenseCtrl implements EventSetter {
    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);

    @FXML
    private ChoiceBox<String> payerChoiceBox;

    @FXML
    private TextField expenseDescriptionTextField;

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
        System.out.println("ADDING EXPENSE");
        this.participantsList = event.getParticipants();
        List<String> payerList = new ArrayList<>();
        this.beneficiaries = new ArrayList<>();
        for (Participant participant : participantsList) {
            payerList.add(participant.getName());
        }
        List<String> currencyList = new ArrayList<String>() {
            {
                add("EUR");
                add("USD");
                add("CHF");
            }
        };

        List<String> expenseTypeList = new ArrayList<String>() {
            {
                add("Drinks");
                add("Travel");
                add("Food");
            }
        };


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

    public boolean isValidPayer(String payer) {
        if (payer.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("No payer selected!");
            alert.showAndWait();
            return false;
        }
        return true;
    }

    public boolean isValidExpenseDescription(String expenseName) {
        if (expenseName.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("No expense name given!");
            alert.showAndWait();
            return false;
        }
        return true;
    }

    public boolean isValidAmount(String amountString) {

//        String amountRegex = "([1-9]+(\\.)?([0-9]){0,2}){1}";
//        Pattern pattern = Pattern.compile(amountRegex);
//        Matcher matcher = pattern.matcher(amountRegex);

        if (amountString.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("No amount given!");
            alert.showAndWait();
            return false;
        }
//        if(matcher.matches()){
//            return true;
//        }
//        if(!matcher.matches()){
//            Alert alert = new Alert(Alert.AlertType.ERROR);
//            alert.setTitle("Error");
//            alert.setHeaderText("Invalid amount, please enter only numbers!");
//            alert.showAndWait();
//            return false;
//        }


        return true;
    }

    public boolean isValidCurrency(String currency) {
        if (currency.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("No currency given!");
            alert.showAndWait();
            return false;
        }
        return true;
    }

    public boolean isValidDate(LocalDate date) {
        String formattedDate = date.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        if (formattedDate.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("No Date given!");
            alert.showAndWait();
            return false;
        }
        return true;
    }

    public boolean isValidSplitType() {
        if (!everyoneRadioButton.isSelected() && !beneficiaryRadioButton.isSelected()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("No split type selected!");
            alert.showAndWait();
            return false;
        }
        return true;
    }

    public boolean isValidBeneficiarySplit(List<?> selectedBeneficiaries) {
        if (selectedBeneficiaries.isEmpty() && beneficiaryRadioButton.isSelected()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("No Beneficiaries selected!");
            alert.showAndWait();
            return false;
        }
        return true;
    }

    public boolean splitEveryone() {
        boolean equalSplit;
        if (everyoneRadioButton.isSelected()) {
            equalSplit = true;
            beneficiaryListView.setVisible(false);
        }
        if (beneficiaryRadioButton.isSelected()) {
            equalSplit = false;
            beneficiaryListView.setVisible(true);

        }
        return isValidSplitType();
    }

    public void addExpenseType(ActionEvent e) {
        expenseTypeListView.setVisible(true);
    }

//    public void hideExpenseTypeList(ActionEvent e) {
//        expenseTypeListView.setVisible(false);
//    }

    @FXML
    public void handleAddExpenseButton(ActionEvent e) {
        String payer = payerChoiceBox.getValue();
        String expenseDescription = expenseDescriptionTextField.getText();
        String amountString = amountTextField.getText();
        String currencyString = currencyChoiceBox.getValue();
        LocalDate expenseDate = dateDatePicker.getValue();
        String formattedDate = expenseDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        ObservableList<Integer> selectedBeneficiariesObservable = beneficiaryListView.getSelectionModel().getSelectedIndices();

        List<Participant> selectedBeneficiariesList = new ArrayList<>();

        if (splitEveryone() == true) {
            selectedBeneficiariesList.addAll(participantsList);
        } else {
            for (Integer index : selectedBeneficiariesObservable) {
                selectedBeneficiariesList.add(participantsList.get(index));
            }
        }

        ObservableList<Integer> selectedTypes = expenseTypeListView.getSelectionModel().getSelectedIndices();

        Participant payerParticipant = participantsList.get(payerChoiceBox.getSelectionModel().getSelectedIndex());
        double amountDouble = Double.parseDouble(amountString);
        CurrencyEnum currency = CurrencyEnum.valueOf(currencyString);
        double money = (double) amountDouble;

        if (!isValidPayer(payer) || !isValidExpenseDescription(expenseDescription) || !isValidAmount(amountString) || !isValidCurrency(currencyString) ||
                !isValidDate(expenseDate) || !isValidSplitType() || !isValidBeneficiarySplit(selectedBeneficiariesList)){
            return;

//        if (payer.isEmpty() || expenseName.isEmpty() || amountTextField.getText().isEmpty() || currencyChoiceBox.getValue().isEmpty() || formattedDate.isEmpty() ||
//               !everyoneRadioButton.isSelected() && !beneficiaryRadioButton.isSelected()) {
//            Alert alert = new Alert(Alert.AlertType.ERROR);
//            alert.setTitle("Error");
//            alert.setHeaderText("Empty Field");
//            alert.setContentText("All fields are required");
//            alert.showAndWait();
        } else {
//            Expense expense = new Expense(new Money(12.0, CurrencyEnum.EUR), participantsList.get(0), LocalDate.now(), participantsList);
            Expense expense;
            if(expenseDescription != null){
                expense = new Expense(money, payerParticipant, expenseDate, participantsList, expenseDescription);
            }else {
                expense = new Expense(money, payerParticipant, expenseDate, participantsList);
            }

//            ServerUtils.addExpense(eventCode, expense);
            //everytime we add expense to DB first convert to EUR the amount
            String date = expenseDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            if(currency.equals(CurrencyEnum.USD)){
                money = (double) (amountDouble * server.USDtoEURbyDate(date));
            }else if(currency.equals(CurrencyEnum.CHF)){
                money = (double) (amountDouble * server.CHFtoEURbyDate(date));
            }
            expense.setEuroCents(money);
            server.addExpense(eventCode, expense);
            this.event = server.getEvent(eventCode);

            System.out.println("Hello");
            handleBackToEventPageExpense();
            System.out.println("beneficiaries:");
            for (Object o : selectedBeneficiariesList) {
                System.out.println(o);
            }
            System.out.println("types:");
            for (Object o : selectedTypes) {
                System.out.println(o);
            }
            System.out.println(payer);
            System.out.println(expenseDescription);
            System.out.print(amountDouble);
            System.out.println(currency);
            System.out.println(formattedDate);
        }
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




