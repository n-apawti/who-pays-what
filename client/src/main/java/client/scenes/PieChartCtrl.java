package client.scenes;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Event;
import commons.finance.Expense;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;

import java.awt.*;
import java.util.*;
import java.util.List;

public class PieChartCtrl {
    @Inject
    public PieChartCtrl(ServerUtils server, MainCtrl mainCtrl) {
        this.server = server;
        this.mainCtrl = mainCtrl;
    }

    @FXML
    private PieChart piechart;

    @FXML
    private Button backButton;
    private final ServerUtils server;
    private final MainCtrl mainCtrl;
    private ResourceBundle bundle = ResourceBundle.getBundle("bundles.language", Locale.getDefault());


    public void refresh(){
        piechart.getData().clear();
        backButton.setText(bundle.getString("backButton"));
        Event event = server.getEvent(mainCtrl.getEventCode());
        Map<String, Double> categoryTotalMap = new HashMap<>();
        List<Expense> expenses = event.getExpenses();
        for (Expense expense : expenses) {
            String category = expense.getCategory() == null ? bundle.getString("other") : expense.getCategory();
            double amount = expense.getEuroCents();
            categoryTotalMap.put(category, categoryTotalMap.getOrDefault(category, 0.0) + amount);
        }

        for (Map.Entry<String, Double> entry : categoryTotalMap.entrySet()) {
            String category = entry.getKey();
            double totalAmount = entry.getValue();
            PieChart.Data slice = new PieChart.Data(category, totalAmount);
            piechart.getData().add(slice);
        }
    }

    public void handleBackToEventPage(){
        piechart.getData().clear();
        mainCtrl.showEventScreen();
    }

}

