package client.scenes;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Event;
import commons.Participant;
import commons.finance.CurrencyEnum;
import commons.finance.Expense;
import jakarta.servlet.http.Part;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.DragEvent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.text.Text;
import javassist.NotFoundException;

import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.google.inject.Guice.createInjector;
import static java.util.List.*;

public class ExpenseCtrl {

    @FXML
    public Label typeWarning;

    @Inject
    public ExpenseCtrl(ServerUtils server, MainCtrl mainCtrl) {
        this.server = server;
        this.mainCtrl = mainCtrl;
    }

    private final ServerUtils server;
    private final MainCtrl mainCtrl;
    @FXML
    public Label payerWarning;
    @FXML
    public Label amountEmptyWarning;
    @FXML
    public Label amountInvalidWarning;
    @FXML
    public Label dateWarning;
    @FXML
    public Label beneficiaryWarning;
    @FXML
    public Text expenseTitle;
    @FXML
    private ChoiceBox<String> payerChoiceBox;

    @FXML
    private TextField expenseDescriptionTextField;
    @FXML
    private TextField expenseName;
    @FXML
    private Label descriptionLabel;
    @FXML
    private Label howToSplitLabel;
    @FXML
    private Label howMuchLabel;
    @FXML
    private Label dateLabel;
    @FXML
    private Label whoPaidLabel;

    @FXML
    private TextField amountTextField;
    @FXML
    private ChoiceBox<String> currencyChoiceBox;

    @FXML
    private DatePicker datePicker;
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
    private ResourceBundle bundle = ResourceBundle.getBundle("bundles.language", Locale.getDefault());

    //idk what these do
    private String origin = "";
    Expense expense;

    public void setEventCode(String userInput) {
        this.eventCode = userInput;
        // You can use this.userInput to access the user input in other methods of this controller
        System.out.println(eventCode);
    }
    public void updateLanguage(ResourceBundle rb){
        bundle = rb;

        payerWarning.setText(bundle.getString("choosePayerWarning"));
        amountEmptyWarning.setText(bundle.getString("enterAmountWarning"));
        amountInvalidWarning.setText(bundle.getString("enterIntegerWarning"));
        dateWarning.setText(bundle.getString("chooseDateWarning"));
        beneficiaryWarning.setText(bundle.getString("chooseBeneficiariesWarning"));
        descriptionLabel.setText(bundle.getString("descriptionLabel"));
        howMuchLabel.setText(bundle.getString("howMuchLabel"));
        dateLabel.setText(bundle.getString("dateLabel"));
        payerChoiceBox.setAccessibleText(bundle.getString("whoPaidLabel"));
        whoPaidLabel.setText(bundle.getString("whoPaidLabel"));
        //currencyChoiceBox.setAccessibleText(bundle.getString("currencyLabel"));
        everyoneRadioButton.setText(bundle.getString("splitEvenlyRadioButton"));
        beneficiaryRadioButton.setText(bundle.getString("splitFewRadioButton"));
        //expenseTypeTextField.setPromptText(bundle.getString("addExpenseTypeButton"));
        expenseTypeButton.setText(bundle.getString("addExpenseTypeButton"));
        addExpenseButton.setText(bundle.getString("addExpenseButton"));
        cancelButton.setText(bundle.getString("cancelButton"));
        expenseSplit.setUserData(bundle.getString("howToSplitLabel"));
        howToSplitLabel.setText(bundle.getString("howToSplitLabel"));
        expenseTitle.setText(bundle.getString("addExpenseTitle"));

    }

    public void initialize(){
        payerWarning.setVisible(false);
        amountEmptyWarning.setVisible(false);
        amountInvalidWarning.setVisible(false);
        dateWarning.setVisible(false);
        beneficiaryWarning.setVisible(false);
        typeWarning.setVisible(false);

        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);

                // Disable future dates
                if (date.isAfter(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #ffc0cb;"); // Optionally, change the style of disabled dates
                }
            }
        });

        payerChoiceBox.setOnKeyPressed((event -> {
            if (event.getCode().equals(KeyCode.ENTER)) {
                payerChoiceBox.show();
            } else if (event.getCode().equals(KeyCode.Q)) {

                payerChoiceBox.hide();
            }}));

        currencyChoiceBox.setOnKeyPressed((event -> {
            if (event.getCode().equals(KeyCode.ENTER)) {
                currencyChoiceBox.show();
            } else if (event.getCode().equals(KeyCode.Q)) {

                currencyChoiceBox.hide();
            }}));

        datePicker.setOnKeyPressed((event ->{
            if(event.getCode().equals(KeyCode.ENTER)){
                datePicker.show();
            } else if (event.getCode().equals(KeyCode.Q)) {

                datePicker.hide();
            }}));

        beneficiaryRadioButton.setOnKeyPressed(event -> {
            if(event.getCode().equals(KeyCode.ENTER)){
                beneficiaryListView.setVisible(true);
                beneficiaryRadioButton.setSelected(true);
            }
            else if(event.getCode().equals(KeyCode.Q)){
                beneficiaryListView.setVisible(false);

            }
        });
        everyoneRadioButton.setOnKeyPressed(event -> {
            if(event.getCode().equals(KeyCode.ENTER)){
                beneficiaryListView.setVisible(false);
                everyoneRadioButton.setSelected(true);
            }
            else if(event.getCode().equals(KeyCode.Q)){
                beneficiaryListView.setVisible(false);
                everyoneRadioButton.setSelected(false);
            }
        });
        expenseTypeListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                expenseTypeListView.setVisible(false);
            }
        });
    }
    public void refresh() {
        expenseDescriptionTextField.setText("");
        amountTextField.setText("");
        datePicker.setValue(null);
        payerChoiceBox.getItems().clear();
        beneficiaryRadioButton.setSelected(false);
        everyoneRadioButton.setSelected(false);
        payerChoiceBox.requestLayout();

        payerWarning.setVisible(false);
        amountEmptyWarning.setVisible(false);
        amountInvalidWarning.setVisible(false);
        dateWarning.setVisible(false);
        beneficiaryWarning.setVisible(false);

//        payerChoiceBox.setOnAction(this::getPayer);

//        gets all currencies into the options of currencyChoiceBox
        currencyChoiceBox.getItems().clear();
        currencyChoiceBox.setValue("EUR");
        currencyChoiceBox.requestLayout();
//        currencyChoiceBox.setOnAction(this::getCurrency);

//        Adds all participants of event to the list of beneficiaries
        beneficiaryListView.getItems().clear();
        beneficiaryListView.requestLayout();

        expenseTypeListView.getItems().clear();
        expenseTypeListView.requestLayout();

        System.out.println("ADDING EXPENSE");
        event = server.getEvent(mainCtrl.getEventCode());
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
//        Adds all participants of event to the list of beneficiaries
        beneficiaryListView.getItems().addAll(payerList);
//        Sets selection mode of BeneficiaryList to MULTIPLE, use CTRL click
        beneficiaryListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
//        Make beneficiaryList Hidden by default
        beneficiaryListView.setVisible(false);

        expenseTypeListView.getItems().addAll(expenseTypeList);
        expenseTypeListView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        expenseTypeListView.setVisible(false);

    }

    public void getPayer(DragEvent e) {
        String payer = payerChoiceBox.getValue();
        System.out.println(payer);
    }

    public boolean isValidPayer(String payer) {
        if (payer == null || payer.isEmpty()) {
            payerWarning.setVisible(true);
            return false;
        }
        payerWarning.setVisible(false);
        return true;
    }

    public boolean isValidAmount(String amountString) {
        if (amountString.isEmpty()) {
            amountEmptyWarning.setVisible(true);
            amountInvalidWarning.setVisible(false);
        } else {
            try {
                double num = Double.parseDouble(amountString);
                if(num <= 0) throw new NumberFormatException();
                else return true;
            } catch (Exception e) {
                amountEmptyWarning.setVisible(false);
                amountInvalidWarning.setVisible(true);
            }
        }
        return false;
    }

    public boolean isValidDate(LocalDate date) {
        if (date == null) {
            dateWarning.setVisible(true);
            return false;
        }
        dateWarning.setVisible(false);
        return true;
    }

    public boolean isValidSplitType() {
        if (!everyoneRadioButton.isSelected() && !beneficiaryRadioButton.isSelected()) {
            beneficiaryWarning.setVisible(true);
            return false;
        }
        beneficiaryWarning.setVisible(false);
        return true;
    }

    public boolean isValidBeneficiarySplit() {
        //Checks if no buttons are selected OR split is selected and no participants have been selected
        if ((!everyoneRadioButton.isSelected() && !beneficiaryRadioButton.isSelected())
                || (beneficiaryRadioButton.isSelected()
                && beneficiaryListView.getSelectionModel().getSelectedItems().isEmpty())) {
            beneficiaryWarning.setVisible(true);
            return false;
        }
        beneficiaryWarning.setVisible(false);
        return true;
    }

    public boolean splitEveryone() {
        //Checks if everyone is selected OR split is selected and all participants have been chosen
        return (everyoneRadioButton.isSelected() ||
                (beneficiaryRadioButton.isSelected()
                        && beneficiaryListView.getSelectionModel().getSelectedItems().size() == participantsList.size()));
    }

    public void addExpenseType(ActionEvent e) {
        expenseTypeListView.setVisible(true);
    }

    @FXML
    public void handleAddExpenseButton(ActionEvent e) {
        String payer = payerChoiceBox.getValue();
        String expenseDescription = expenseDescriptionTextField.getText();
        String amountString = amountTextField.getText();
        String currencyString = currencyChoiceBox.getValue();
        LocalDate expenseDate = datePicker.getValue();
        String expenseType = expenseTypeListView.getSelectionModel().getSelectedItem();
        if (isValidPayer(payer)
                & isValidAmount(amountString)
                & isValidDate(expenseDate)
                & isValidSplitType()
                & isValidBeneficiarySplit()
                & isValidType(expenseType)) {

            List<Participant> selectedBeneficiariesList = new ArrayList<>();

            if (splitEveryone()) {
                selectedBeneficiariesList.addAll(participantsList);
            } else {
                ObservableList<Integer> selectedBeneficiariesObservable = beneficiaryListView.getSelectionModel().getSelectedIndices();

                for (Integer index : selectedBeneficiariesObservable) {
                    selectedBeneficiariesList.add(participantsList.get(index));
                }
            }

            ObservableList<Integer> selectedTypes = expenseTypeListView.getSelectionModel().getSelectedIndices();

            Participant payerParticipant = participantsList.get(payerChoiceBox.getSelectionModel().getSelectedIndex());
            double amountDouble = Double.parseDouble(amountString);
            CurrencyEnum currency = CurrencyEnum.valueOf(currencyString);
            double money = (double) amountDouble;

            String formattedDate = expenseDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));

//            Expense expense = new Expense(new Money(12.0, CurrencyEnum.EUR), participantsList.get(0), LocalDate.now(), participantsList);
            Expense expense;
            if (expenseDescription != null) {
                expense = new Expense(money, payerParticipant, expenseDate, selectedBeneficiariesList, expenseDescription);
            } else {
                expense = new Expense(money, payerParticipant, expenseDate, selectedBeneficiariesList);
            }
            if (expenseType != null){
                expense.setCategory(expenseType);
            }

//            ServerUtils.addExpense(eventCode, expense);
            //everytime we add expense to DB first convert to EUR the amount
            String date = expenseDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            if (currency.equals(CurrencyEnum.USD)) {
                money = (double) (amountDouble * server.USDtoEURbyDate(date));
            } else if (currency.equals(CurrencyEnum.CHF)) {
                money = (double) (amountDouble * server.CHFtoEURbyDate(date));
            }
            expense.setEuroCents(money);
            server.addExpense(mainCtrl.getEventCode(), expense);
            this.event = server.getEvent(mainCtrl.getEventCode());

            System.out.println("Hello");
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

            handleBackToEventPageExpense();
        }
//        Expense expense = new Expense(money, payerParticipant, expenseDate, participantsList);
//        System.out.println(expense.toString());
    }

    private boolean isValidType(String type) {
        if(type == null) {
            typeWarning.setVisible(true);
            return false;
        }
        typeWarning.setVisible(false);
        return true;
    }

    @FXML
    public void handleBackToEventPageExpense() {
        mainCtrl.showEventScreen();
    }

    @FXML
    public void handleEveryoneSplit() {
        beneficiaryListView.setVisible(false);
    }

    public void handleSomeSplit() {
        beneficiaryListView.setVisible(true);
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public void setExpenseDetails(Expense expense) {
        refresh();
        //payerchoicebox
        payerChoiceBox.setValue(expense.getPayer().getName());
        expenseDescriptionTextField.setText(expense.getDescription());
        amountTextField.setText(String.valueOf(expense.getEuroCents()));
        CurrencyEnum cur = CurrencyEnum.valueOf(server.getConfig().getCurrency());
        currencyChoiceBox.setValue(cur.toString());
        datePicker.setValue(expense.getDate());
        if(expense.getBeneficiaries().size() == event.getParticipants().size()) {
            everyoneRadioButton.setSelected(true);
            beneficiaryRadioButton.setSelected(false);
        } else {
            everyoneRadioButton.setSelected(false);
            beneficiaryRadioButton.setSelected(true);
            for (Participant participant: expense.getBeneficiaries()) {
                beneficiaryListView.getSelectionModel().select(participant.getName());
            }
        }
        expenseTypeListView.getSelectionModel().select(expense.getCategory());
    }

    @FXML
    private void handleUpdateButton() {
        String payerName = payerChoiceBox.getValue();
        Participant payer = event.getParticipants().stream()
                .filter(participant -> participant.getName().equals(payerName))
                .findFirst()
                .orElse(expense.getPayer());

        expense.setPayer(payer);
        expense.setDescription(expenseDescriptionTextField.getText());
        CurrencyEnum cur = CurrencyEnum.valueOf(currencyChoiceBox.getValue());
        double rate = 1.0;
        if (!cur.equals(CurrencyEnum.EUR)) {
            String date = datePicker.getValue().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            if (cur.equals(CurrencyEnum.USD)) {
                rate = server.USDtoEURbyDate(date);
            } else if (cur.equals(CurrencyEnum.CHF)) {
                rate = server.CHFtoEURbyDate(date);
            }
        }

        try {
            double amount = Double.parseDouble(amountTextField.getText());
            expense.setEuroCents(amount*rate);
        } catch (NumberFormatException e) {
            // Handle parsing error (e.g., show error message to the user)
        }

        expense.setDate(datePicker.getValue());

        List<Participant> selectedBeneficiaries = new ArrayList<>();
        if(everyoneRadioButton.isSelected()) {
            selectedBeneficiaries = event.getParticipants();
        } else {
            for (String selectedBeneficiary : beneficiaryListView.getSelectionModel().getSelectedItems()) {
                Participant beneficiary = participantsList.stream()
                        .filter(participant -> participant.getName().equals(selectedBeneficiary))
                        .findFirst()
                        .orElse(null);
                if (beneficiary != null) {
                    selectedBeneficiaries.add(beneficiary);
                }
            }
        }
        expense.setBeneficiaries(selectedBeneficiaries);
        expense.setCategory(expenseTypeListView.getSelectionModel().getSelectedItem());
        Expense updatedExpense = server.editExpense(mainCtrl.getEventCode(), expense.getId(), expense);
        handleBackToEventPageExpense();
    }

    public void handleRemoveButton() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(bundle.getString("confirmDeletion"));
        alert.setHeaderText(bundle.getString("deleteExpense?"));
        alert.setContentText(bundle.getString("okOrCancelExpense"));
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                server.deleteExpense(mainCtrl.getEventCode(), expense.getId());
                alert.close();
                handleBackToEventPageExpense();
            } else {
                alert.close();
                System.out.println("Cancelled event deletion");
            }
        });

    }

    public ServerUtils getServer() {
        return server;
    }

    public MainCtrl getMainCtrl() {
        return mainCtrl;
    }

    public Event getEvent() {
        return event;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }
}
