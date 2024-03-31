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
import javafx.scene.text.Text;
import javassist.NotFoundException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static com.google.inject.Guice.createInjector;

public class ExpenseCtrl {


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
                Integer.parseInt(amountString);
                return true;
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
        if (isValidPayer(payer)
                & isValidAmount(amountString)
                & isValidDate(expenseDate)
                & isValidSplitType()
                & isValidBeneficiarySplit()) {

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

    @FXML
    private void handleBackToEventPageExpense() {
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
        currencyChoiceBox.setValue("EUR");
        datePicker.setValue(expense.getDate());
        if(expense.getBeneficiaries().size() == event.getParticipants().size()) {
            everyoneRadioButton.setSelected(true);
            beneficiaryRadioButton.setSelected(false);
        } else {
            everyoneRadioButton.setSelected(false);
            beneficiaryRadioButton.setSelected(true);
            //beneficiaryListView.setItems();
        }
        //type
    }

    @FXML
    private void handleUpdateButton() {
//but then for this case
//        if (name.isEmpty() || email.isEmpty() || iban.isEmpty() || bic.isEmpty()){
//            nameWarning.setVisible(name.isEmpty());
//            emailWarning.setVisible(email.isEmpty());
//            ibanWarning.setVisible(iban.isEmpty());
//            bicWarning.setVisible(bic.isEmpty());
//            return;
//        }
        //payer finder
        Participant payer = expense.getPayer();
        for (Participant participant : event.getParticipants()) {
            System.out.println(participant.getName()+"  "+payerChoiceBox.getValue());
            if (participant.getName() == payerChoiceBox.getValue()) payer = participant;
        }
        //
        expense.setPayer(payer);
        expense.setDescription(expenseDescriptionTextField.getText());
        expense.setEuroCents(Double.parseDouble(amountTextField.getText()));
        expense.setDate(datePicker.getValue());
        server.editExpense(mainCtrl.getEventCode(), expense.getId(), expense);
    }
    @FXML
    private void handleRemoveButton() {
        server.deleteExpense(mainCtrl.getEventCode(), expense.getId());
        handleBackToEventPageExpense();
    }

    public ServerUtils getServer() {
        return server;
    }

    public MainCtrl getMainCtrl() {
        return mainCtrl;
    }

    public Label getPayerWarning() {
        return payerWarning;
    }

    public void setPayerWarning(Label payerWarning) {
        this.payerWarning = payerWarning;
    }

    public Label getAmountEmptyWarning() {
        return amountEmptyWarning;
    }

    public void setAmountEmptyWarning(Label amountEmptyWarning) {
        this.amountEmptyWarning = amountEmptyWarning;
    }

    public Label getAmountInvalidWarning() {
        return amountInvalidWarning;
    }

    public void setAmountInvalidWarning(Label amountInvalidWarning) {
        this.amountInvalidWarning = amountInvalidWarning;
    }

    public Label getDateWarning() {
        return dateWarning;
    }

    public void setDateWarning(Label dateWarning) {
        this.dateWarning = dateWarning;
    }

    public Label getBeneficiaryWarning() {
        return beneficiaryWarning;
    }

    public void setBeneficiaryWarning(Label beneficiaryWarning) {
        this.beneficiaryWarning = beneficiaryWarning;
    }

    public Button getAddExpenseButton() {
        return addExpenseButton;
    }

    public void setAddExpenseButton(Button addExpenseButton) {
        this.addExpenseButton = addExpenseButton;
    }

    public Button getCancelButton() {
        return cancelButton;
    }

    public void setCancelButton(Button cancelButton) {
        this.cancelButton = cancelButton;
    }

    public Event getEvent() {
        return event;
    }

    public String getEventCode() {
        return eventCode;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public List<Participant> getParticipantsList() {
        return participantsList;
    }

    public void setParticipantsList(List<Participant> participantsList) {
        this.participantsList = participantsList;
    }

    public List<Participant> getBeneficiaries() {
        return beneficiaries;
    }

    public void setBeneficiaries(List<Participant> beneficiaries) {
        this.beneficiaries = beneficiaries;
    }

    public ResourceBundle getBundle() {
        return bundle;
    }

    public void setBundle(ResourceBundle bundle) {
        this.bundle = bundle;
    }

    public Text getExpenseTitle() {
        return expenseTitle;
    }

    public void setExpenseTitle(Text expenseTitle) {
        this.expenseTitle = expenseTitle;
    }

    public ChoiceBox<String> getPayerChoiceBox() {
        return payerChoiceBox;
    }

    public void setPayerChoiceBox(ChoiceBox<String> payerChoiceBox) {
        this.payerChoiceBox = payerChoiceBox;
    }

    public TextField getExpenseDescriptionTextField() {
        return expenseDescriptionTextField;
    }

    public void setExpenseDescriptionTextField(TextField expenseDescriptionTextField) {
        this.expenseDescriptionTextField = expenseDescriptionTextField;
    }

    public Label getDescriptionLabel() {
        return descriptionLabel;
    }

    public void setDescriptionLabel(Label descriptionLabel) {
        this.descriptionLabel = descriptionLabel;
    }

    public Label getHowToSplitLabel() {
        return howToSplitLabel;
    }

    public void setHowToSplitLabel(Label howToSplitLabel) {
        this.howToSplitLabel = howToSplitLabel;
    }

    public Label getHowMuchLabel() {
        return howMuchLabel;
    }

    public void setHowMuchLabel(Label howMuchLabel) {
        this.howMuchLabel = howMuchLabel;
    }

    public Label getDateLabel() {
        return dateLabel;
    }

    public void setDateLabel(Label dateLabel) {
        this.dateLabel = dateLabel;
    }

    public Label getWhoPaidLabel() {
        return whoPaidLabel;
    }

    public void setWhoPaidLabel(Label whoPaidLabel) {
        this.whoPaidLabel = whoPaidLabel;
    }

    public TextField getAmountTextField() {
        return amountTextField;
    }

    public void setAmountTextField(TextField amountTextField) {
        this.amountTextField = amountTextField;
    }

    public ChoiceBox<String> getCurrencyChoiceBox() {
        return currencyChoiceBox;
    }

    public void setCurrencyChoiceBox(ChoiceBox<String> currencyChoiceBox) {
        this.currencyChoiceBox = currencyChoiceBox;
    }

    public DatePicker getDatePicker() {
        return datePicker;
    }

    public void setDatePicker(DatePicker datePicker) {
        this.datePicker = datePicker;
    }

    public RadioButton getEveryoneRadioButton() {
        return everyoneRadioButton;
    }

    public void setEveryoneRadioButton(RadioButton everyoneRadioButton) {
        this.everyoneRadioButton = everyoneRadioButton;
    }

    public RadioButton getBeneficiaryRadioButton() {
        return beneficiaryRadioButton;
    }

    public void setBeneficiaryRadioButton(RadioButton beneficiaryRadioButton) {
        this.beneficiaryRadioButton = beneficiaryRadioButton;
    }

    public ToggleGroup getExpenseSplit() {
        return expenseSplit;
    }

    public void setExpenseSplit(ToggleGroup expenseSplit) {
        this.expenseSplit = expenseSplit;
    }

    public ListView<String> getBeneficiaryListView() {
        return beneficiaryListView;
    }

    public void setBeneficiaryListView(ListView<String> beneficiaryListView) {
        this.beneficiaryListView = beneficiaryListView;
    }

    public TextField getExpenseTypeTextField() {
        return expenseTypeTextField;
    }

    public void setExpenseTypeTextField(TextField expenseTypeTextField) {
        this.expenseTypeTextField = expenseTypeTextField;
    }

    public ListView<String> getExpenseTypeListView() {
        return expenseTypeListView;
    }

    public void setExpenseTypeListView(ListView<String> expenseTypeListView) {
        this.expenseTypeListView = expenseTypeListView;
    }

    public Button getExpenseTypeButton() {
        return expenseTypeButton;
    }

    public void setExpenseTypeButton(Button expenseTypeButton) {
        this.expenseTypeButton = expenseTypeButton;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }
}
