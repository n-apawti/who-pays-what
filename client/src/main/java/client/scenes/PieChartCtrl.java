package client.scenes;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Event;
import commons.finance.Expense;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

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
    private VBox parent;

    @FXML
    private Button backButton;

    @FXML
    private Label noExpenses;
    private final ServerUtils server;
    private final MainCtrl mainCtrl;
    private ResourceBundle bundle = ResourceBundle
            .getBundle("bundles.language", Locale.getDefault());

    /**
     * @param rb resource bundle from which to take strings
     */
    public void updateLanguage(ResourceBundle rb) {
        bundle = rb;
        backButton.setText(bundle.getString("backButton"));
        noExpenses.setText(bundle.getString("noExpensesFound"));
    }
    /**
     * Refresher for the pie chart page
     */
    public void refresh() {
        noExpenses.setVisible(false);

        backButton.setText(bundle.getString("backButton"));
        Event event = server.getEvent(mainCtrl.getEventCode());
        Map<String, Double> categoryTotalMap = categoryMap(event.getExpenses());
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();

        for (Map.Entry<String, Double> entry : categoryTotalMap.entrySet()) {
            String category = entry.getKey();
            double totalAmount = entry.getValue();
            PieChart.Data slice = new PieChart.Data(category, totalAmount);
            pieChartData.add(slice);
        }
        if (pieChartData.isEmpty()) {
            noExpenses.setVisible(true);
            noExpenses.setText(bundle.getString("noExpensesFound"));
        } else {
            PieChart pieChart = new PieChart(pieChartData);
            pieChart.setTitle(bundle.getString("statisticsText"));
            pieChart.setMaxHeight(300);
            pieChart.setMaxWidth(500);
            pieChart.setLegendSide(Side.LEFT);
            pieChart.setLabelsVisible(false);
            parent.getChildren().add(pieChart);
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
        try {
            PieChart pieChart = (PieChart) parent.getChildren().getLast();
            parent.getChildren().removeLast();
        } catch (Exception ignored) {
        }
        mainCtrl.showEventScreen();
    }

}

