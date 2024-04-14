package client.scenes;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Event;
import commons.Participant;
import commons.finance.Expense;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.io.IOException;
import java.net.URL;
import java.util.*;

public class OpenDebtsCtrl implements Initializable {

    /**
     * Injected constructor for OpenDebsControl
     *
     * @param server   server
     * @param mainCtrl main control
     */
    @Inject
    public OpenDebtsCtrl(ServerUtils server, MainCtrl mainCtrl) {
        this.server = server;
        this.mainCtrl = mainCtrl;
    }

    private final ServerUtils server;
    private final MainCtrl mainCtrl;

    private List<Participant> participants; // Initialize the participants list
    private List<Expense> expenses;

    @FXML
    private ResourceBundle resources;

    private Event event;
    private String eventCode;
    private String eventName;
    @FXML
    private VBox scrollVbox;

    @FXML
    private Button backButton;

    @FXML
    private ScrollPane debtScrollPane;

    @FXML
    private AnchorPane scrollAnchorPane;
    @FXML
    private Text pageTitle;

    private ResourceBundle bundle = ResourceBundle.getBundle("bundles.language");


    @FXML
    void handleBackToEventPageDebts() {
        scrollVbox.getChildren().clear();
        scrollVbox.requestLayout();
        mainCtrl.showEventScreen();
    }

    /**
     * Initializer for adding a new participant
     *
     * @param location
     * @param resources
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        server.registerForUpdate(str -> {
            Platform.runLater(() -> {
                if (event != null && str.equals(event.getInviteCode())) {
                    System.out.println("Participant added");
                    refresh(); // Update the UI after receiving an update
                }

            });
        }, mainCtrl.getEventCode());
    }

    /**
     * Refreshes the openDebts page
     */
    @FXML
    public void refresh() {
        scrollVbox.getChildren().clear();
        event = server.getEvent(mainCtrl.getEventCode());
        if (event == null || event.getExpenses() == null) return;
        expenses = event.getExpenses();
        Map<List<Long>, Double> debts = calculateDebts(expenses);
        addDebtElements(debts);
    }

    /**
     * Method to calculate the debts for each participant
     * @param debtExpenses list of expenses
     * @return a map of ids of participants and the amount owed
     */
    public Map<List<Long>, Double> calculateDebts(List<Expense> debtExpenses) {
        Map<List<Long>, Double> debts = new HashMap<>();

        for (Expense e : debtExpenses) {
            Participant payer = e.getPayer();
            long pID = payer.getId();
            double cost = e.getEuroCents();
            int bCount = e.getBeneficiaries().size();
            double splitCost = cost / (double) bCount;
            for (Participant beneficiary : e.getBeneficiaries()) {
                long bID = beneficiary.getId();
                if (bID == pID) continue;
                List<Long> ids;
                if (bID < pID) {
                    ids = Arrays.asList(bID, pID);
                    if (!debts.containsKey(ids)) {
                        debts.put(ids, 0D);
                    }
                    debts.put(ids, debts.get(ids) - splitCost);
                } else {
                    ids = Arrays.asList(pID, bID);
                    if (!debts.containsKey(ids)) {
                        debts.put(ids, 0D);
                    }
                    debts.put(ids, debts.get(ids) + splitCost);
                }
            }
        }
        return debts;
    }

    private void addDebtElements(Map<List<Long>, Double> debtsToAdd) {
        debtsToAdd.forEach((ids, debt) -> {
            if (debt < 0) {
                addDebtElement(ids.get(0), ids.get(1), Math.abs(debt));
            } else if (debt > 0) {
                addDebtElement(ids.get(1), ids.get(0), Math.abs(debt));
            }
        });
    }

    /**
     * Method to add a debt element
     *
     * @param id1  person 1 involved
     * @param id2  person 2 involved
     * @param debt amount owed
     */
    public void addDebtElement(long id1, long id2, double debt) {
        Participant p1;
        Participant p2;
        try {
            p1 = event.getParticipants().stream().filter(p -> p.getId() == id1)
                    .toList().getFirst();
        } catch (Exception e) {
            return;
        }
        try {
            p2 = event.getParticipants().stream().filter(p -> p.getId() == id2)
                    .toList().getFirst();
        } catch (Exception e) {
            return;
        }
        if (p1 == null || p2 == null) return;
        FXMLLoader loader = new FXMLLoader(getClass()
                .getResource("/client/scenes/DebtElement.fxml"), bundle);
        Parent debtElementRoot;
        try {
            debtElementRoot = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        DebtElementCtrl controller = loader.getController();

        controller.setParticipant1(p1);
        controller.setParticipant2(p2);
        controller.setDebt(debt);
        controller.setServer(server);
        controller.setMainCtrl(mainCtrl);
        controller.refresh(bundle);
        scrollVbox.getChildren().add(debtElementRoot);
    }

    /**
     * Updates the language on openDebts page
     *
     * @param rb
     */
    public void updateLanguage(ResourceBundle rb) {
        bundle = rb;
        backButton.setText(bundle.getString("backButton"));
        pageTitle.setText(bundle.getString("openDebts"));
    }

    /**
     * Getter for event
     *
     * @return event
     */
    public Event getEvent() {
        return event;
    }

    /**
     * Getter for event code
     *
     * @return eventcode
     */
    public String getEventCode() {
        return eventCode;
    }

    /**
     * Get the back button
     *
     * @return back button
     */
    public Button getBackButton() {
        return backButton;
    }

    /**
     * Set the back button
     *
     * @param backButton
     */
    public void setBackButton(Button backButton) {
        this.backButton = backButton;
    }

    /**
     * Shuts the thread down
     */
    public void stop() {
        server.stopUpdates();
    }


}
