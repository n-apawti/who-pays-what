package client.scenes;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Event;
import commons.Participant;
import commons.finance.CurrencyEnum;
import commons.finance.Expense;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.DragEvent;
import javafx.scene.input.KeyCode;
import javafx.scene.text.Text;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static client.scenes.MainCtrl.*;

public class ExpenseCtrl {

    @FXML
    private Label typeWarning;

    /**
     * Constructor for the ExpenseCtrl
     * @param server ServerUtils
     * @param mainCtrl MainCtrl
     */
    @Inject
    public ExpenseCtrl(ServerUtils server, MainCtrl mainCtrl) {
        this.server = server;
        this.mainCtrl = mainCtrl;
    }

    private final ServerUtils server;
    private final MainCtrl mainCtrl;
    @FXML
    private Label payerWarning;
    @FXML
    private Label amountEmptyWarning;
    @FXML
    private Label amountInvalidWarning;
    @FXML
    private Label dateWarning;
    @FXML
    private Label beneficiaryWarning;
    @FXML
    private Text expenseTitle;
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
    private ResourceBundle bundle=ResourceBundle.getBundle("bundles.language", Locale.getDefault());

    //idk what these do
    private String origin = "";
    private Expense expense;

    /**
     * Setter for the expense
     * @param expense Expense
     */
    public void setExpense(Expense expense) {
        this.expense = expense;
    }

    /**
     * Setter for the event code
     * @param userInput String
     */
    public void setEventCode(String userInput) {
        this.eventCode = userInput;
        // You can use this.userInput to access the user input in other methods of this controller
        System.out.println(eventCode);
    }

    /**
     * update the language of the ExpenseCtrl
     * @param rb ResourceBundle
     */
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

    /**
     * Initialize the ExpenseCtrl
     */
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
                    setStyle("-fx-background-color: #ffc0cb;");
                }
            }
        });

        noMouseLogic1();

        noMouseLogic2();
        noMouselogic3();
    }

    /**
     * Logic for no mouse needed for the ExpenseCtrl
     */
    private void noMouselogic3() {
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

    /**
     * Logic for no mouse needed for the ExpenseCtrl
     */
    private void noMouseLogic2() {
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
    }

    /**
     * Logic for no mouse needed for the ExpenseCtrl
     */
    private void noMouseLogic1() {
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
    }

    /**
     * Refresh the ExpenseCtrl
     */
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

        refreshPar2Logic();

    }

    private void refreshPar2Logic() {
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

    /**
     * Getter for the payer
     * @param e DragEvent
     */
    public void getPayer(DragEvent e) {
        String payer = payerChoiceBox.getValue();
        System.out.println(payer);
    }

    /**
     * check if valid payer
     * @param payer  name of payer
     * @return boolean true/false
     */
    public boolean isValidPayer(String payer) {
        if (payer == null || payer.isEmpty()) {
            payerWarning.setVisible(true);
            return false;
        }
        payerWarning.setVisible(false);
        return true;
    }

    /**
     * check if valid amount
     * @param amountString amount
     * @return boolean true/false
     */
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
    /**
     * check if valid date
     * @param date date
     * @return boolean true/false
     */
    public boolean isValidDate(Date date) {
        if (date == null) {
            dateWarning.setVisible(true);
            return false;
        }
        dateWarning.setVisible(false);
        return true;
    }
    /**
     * check if valid split type
     * @return boolean true/false
     */
    public boolean isValidSplitType() {
        if (!everyoneRadioButton.isSelected() && !beneficiaryRadioButton.isSelected()) {
            beneficiaryWarning.setVisible(true);
            return false;
        }
        beneficiaryWarning.setVisible(false);
        return true;
    }
    /**
     * check if valid beneficiary split
     * @return boolean true/false
     */
    public boolean isValidBeneficiarySplit() {
        //Check if no buttons are selected OR split is selected & no participants have been selected
        if ((!everyoneRadioButton.isSelected() && !beneficiaryRadioButton.isSelected())
                || (beneficiaryRadioButton.isSelected()
                && beneficiaryListView.getSelectionModel().getSelectedItems().isEmpty())) {
            beneficiaryWarning.setVisible(true);
            return false;
        }
        beneficiaryWarning.setVisible(false);
        return true;
    }
    /**
     * check if valid split for everyone
     * @return boolean true/false
     */
    public boolean splitEveryone() {
        //Checks if everyone is selected OR split is selected and all participants have been chosen
        return (everyoneRadioButton.isSelected() ||
                (beneficiaryRadioButton.isSelected()
                        && beneficiaryListView.getSelectionModel().getSelectedItems().size()
                        == participantsList.size()));
    }
    /**
     * add expense type
     * @param e ActionEvent
     */
    public void addExpenseType(ActionEvent e) {
        expenseTypeListView.setVisible(true);
    }

    /**
     * add expense logic
     * @param e ActionEvent
     */
    @FXML
    public void handleAddExpenseButton(ActionEvent e) {
        String payer = payerChoiceBox.getValue();
        String expenseDescription = expenseDescriptionTextField.getText();
        String amountString = amountTextField.getText();
        String currencyString = currencyChoiceBox.getValue();
        Date expenseDate = convertToDate(datePicker.getValue());
        String expenseType = expenseTypeListView.getSelectionModel().getSelectedItem();
        if (isValidPayer(payer)
                & isValidAmount(amountString)
                & isValidDate(expenseDate)
                & isValidSplitType()
                & isValidBeneficiarySplit()
                & isValidType(expenseType)) {

            List<Participant> selectedBeneficiariesList = new ArrayList<>();

            checkForSplit(selectedBeneficiariesList);

            ObservableList<Integer> selectedTypes =
                    expenseTypeListView.getSelectionModel().getSelectedIndices();

            Participant payerParticipant = participantsList.
                    get(payerChoiceBox.getSelectionModel().getSelectedIndex());
            double amountDouble = Double.parseDouble(amountString);
            CurrencyEnum currency = CurrencyEnum.valueOf(currencyString);
            double money = (double) amountDouble;

            String formattedDate = DATEFORMAT.format(expenseDate);
            
            Expense expense = makeExpense(expenseDescription,
                    money, payerParticipant, expenseDate, selectedBeneficiariesList, expenseType);

//            ServerUtils.addExpense(eventCode, expense);
            //everytime we add expense to DB first convert to EUR the amount
            String date = DATEFORMAT.format(expenseDate);
            LocalDate localDate = convertToLocalDate(expenseDate);
            if (currency.equals(CurrencyEnum.USD)) {
                money = (double) (amountDouble * server.uSDtoEURbyDate(localDate.toString()));
            } else if (currency.equals(CurrencyEnum.CHF)) {
                money = (double) (amountDouble * server.cHFtoEURbyDate(localDate.toString()));
            }
            expense.setEuroCents(money);
            server.addExpense(mainCtrl.getEventCode(), expense);
            this.event = server.getEvent(mainCtrl.getEventCode());
            handleBackToEventPageExpense();
        }
    }

    /**
     * make expense
     * @param expenseDescription description
     * @param money amount
     * @param payerParticipant payer
     * @param expenseDate date
     * @param selectedBeneficiariesList list of beneficiaries
     * @param expenseType type
     * @return Expense
     */
    private static @NotNull Expense makeExpense(String expenseDescription
            , double money, Participant payerParticipant, Date expenseDate,
                                                List<Participant> selectedBeneficiariesList,
                                                String expenseType) {
        Expense expense;
        if (expenseDescription != null) {
            expense = new Expense(money, payerParticipant, expenseDate,
                    selectedBeneficiariesList, expenseDescription);
        } else {
            expense = new Expense(money, payerParticipant, expenseDate, selectedBeneficiariesList);
        }
        if (expenseType != null){
            expense.setCategory(expenseType);
        }
        return expense;
    }

    /**
     * check for split
     * @param selectedBeneficiariesList list of beneficiaries
     */
    private void checkForSplit(List<Participant> selectedBeneficiariesList) {
        if (splitEveryone()) {
            selectedBeneficiariesList.addAll(participantsList);
        } else {
            ObservableList<Integer> selectedBeneficiariesObservable
                    = beneficiaryListView.getSelectionModel().getSelectedIndices();

            for (Integer index : selectedBeneficiariesObservable) {
                selectedBeneficiariesList.add(participantsList.get(index));
            }
        }
    }

    /**
     * check if valid type
     * @param type type
     */
    private boolean isValidType(String type) {
        if(type == null) {
            typeWarning.setVisible(true);
            return false;
        }
        typeWarning.setVisible(false);
        return true;
    }

    /**
     * cancel expense/go back to event page
     */
    @FXML
    public void handleBackToEventPageExpense() {
        mainCtrl.showEventScreen();
    }

    /**
     * split everyone so set split list to invisible
     */
    @FXML
    public void handleEveryoneSplit() {
        beneficiaryListView.setVisible(false);
    }
    /**
     * split beneficiary so set split list to visible
     */
    public void handleSomeSplit() {
        beneficiaryListView.setVisible(true);
    }

    /**
     * Setter for the event
     * @param event Event
     */
    public void setEvent(Event event) {
        this.event = event;
    }

    /**
     * Set the expense details
     * @param expense Expense
     */
    public void setExpenseDetails(Expense expense) {
        refresh();
        //payerchoicebox
        payerChoiceBox.setValue(expense.getPayer().getName());
        expenseDescriptionTextField.setText(expense.getDescription());
        amountTextField.setText(String.valueOf(expense.getEuroCents()));
        CurrencyEnum cur = CurrencyEnum.valueOf(server.getConfig().getCurrency());
        currencyChoiceBox.setValue(cur.toString());
        datePicker.setValue(convertToLocalDate(expense.getDate()));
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

    /**
     *  hnadle update button to update the expens
     */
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
                rate = server.uSDtoEURbyDate(date);
            } else if (cur.equals(CurrencyEnum.CHF)) {
                rate = server.cHFtoEURbyDate(date);
            }
        }

        try {
            double amount = Double.parseDouble(amountTextField.getText());
            expense.setEuroCents(amount*rate);
        } catch (NumberFormatException e) {
            // Handle parsing error (e.g., show error message to the user)
        }

        expense.setDate(convertToDate(datePicker.getValue()));

        List<Participant> selectedBeneficiaries = new ArrayList<>();
        selectedBeneficiaries = handleBeneficiars(selectedBeneficiaries);
        expense.setBeneficiaries(selectedBeneficiaries);
        expense.setCategory(expenseTypeListView.getSelectionModel().getSelectedItem());
        Expense updatedExpense =server.editExpense(mainCtrl.getEventCode(),expense.getId(),expense);
        handleBackToEventPageExpense();
    }
    /**
     * handle beneficiaries
     * @param selectedBeneficiaries list of beneficiaries
     * @return list of beneficiaries
     */
    private List<Participant> handleBeneficiars(List<Participant> selectedBeneficiaries) {
        if(everyoneRadioButton.isSelected()) {
            selectedBeneficiaries = event.getParticipants();
        } else {
            for (String selectedBeneficiary :
                    beneficiaryListView.getSelectionModel().getSelectedItems()) {
                Participant beneficiary = participantsList.stream()
                        .filter(participant -> participant.getName().equals(selectedBeneficiary))
                        .findFirst()
                        .orElse(null);
                if (beneficiary != null) {
                    selectedBeneficiaries.add(beneficiary);
                }
            }
        }
        return selectedBeneficiaries;
    }
    /**
     * handle remove button to remove the expense
     */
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

    /**
     * Getter for the ServerUtils
     * @return the serverUtils
     */
    public ServerUtils getServer() {
        return server;
    }

    /**
     * Getter for the MainCtrl
     * @return the mainCtrl
     */
    public MainCtrl getMainCtrl() {
        return mainCtrl;
    }
    /**
     * Getter for the event
     * @return the event
     */
    public Event getEvent() {
        return event;
    }
    /**
     * setter for the Origin
     * @param origin the origin as a string
     */
    public void setOrigin(String origin) {
        this.origin = origin;
    }
}
