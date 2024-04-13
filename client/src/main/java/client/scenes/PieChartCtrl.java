package client.scenes;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Event;
import commons.finance.Expense;
import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.util.*;
import java.util.List;

public class PieChartCtrl {

    /**
     * Injected constructor for PieChartCtrl
     *
     * @param server
     * @param mainCtrl
     */
    @Inject
    public PieChartCtrl(ServerUtils server, MainCtrl mainCtrl) {
        this.server = server;
        this.mainCtrl = mainCtrl;
    }

    @FXML
    private PieChart piechart;

    @FXML
    private Button backButton;

    @FXML
    private Label noExpenses;
    private final ServerUtils server;
    private final MainCtrl mainCtrl;
    private ResourceBundle bundle = ResourceBundle
            .getBundle("bundles.language", Locale.getDefault());


    /**
     * Refresher for the pie chart page
     */
    public void refresh() {
        noExpenses.setVisible(false);
        piechart.setVisible(true);
        piechart.getData().clear();
        backButton.setText(bundle.getString("backButton"));
        Event event = server.getEvent(mainCtrl.getEventCode());
        Map<String, Double> categoryTotalMap = categoryMap(event.getExpenses());


        for (Map.Entry<String, Double> entry : categoryTotalMap.entrySet()) {
            String category = entry.getKey();
            double totalAmount = entry.getValue();
            PieChart.Data slice = new PieChart.Data(category, totalAmount);

            piechart.getData().add(slice);
        }
        if (piechart.getData().isEmpty()) {
            noExpenses.setVisible(true);
            piechart.setVisible(false);
        }
    }

    /**
     * Maps the sum of all expenses to a tag
     *
     * @param expenses list of expenses
     * @return the map tag ->value
     */
    public Map<String, Double> categoryMap(List<Expense> expenses) {
        Map<String, Double> categoryTotalMap = new HashMap<>();
        for (Expense expense : expenses) {
            String category = expense.getCategory() == null ? bundle.getString("other")
                    : expense.getCategory();
            double amount = expense.getEuroCents();
            if (expense.isTransfer()) continue;
            categoryTotalMap.put(category, categoryTotalMap.getOrDefault(category, 0.0) + amount);
        }
        return categoryTotalMap;
    }

    /**
     * Handling the return to the event page
     */
    public void handleBackToEventPage() {
        piechart.getData().clear();
        mainCtrl.showEventScreen();
    }

}

