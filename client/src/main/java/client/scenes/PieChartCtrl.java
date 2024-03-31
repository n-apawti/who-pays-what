package client.scenes;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Event;
import commons.finance.Expense;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;

import java.util.*;

public class PieChartCtrl {
    @Inject
    public PieChartCtrl(ServerUtils server, MainCtrl mainCtrl) {
        this.server = server;
        this.mainCtrl = mainCtrl;
    }

    @FXML
    private PieChart piechart;
    private final ServerUtils server;
    private final MainCtrl mainCtrl;
    private ResourceBundle bundle = ResourceBundle.getBundle("bundles.language", Locale.getDefault());


    public void refresh(){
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

}

