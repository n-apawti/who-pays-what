package client.scenes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.Mockito.*;

import client.scenes.DebtElementCtrl;
import client.scenes.MainCtrl;
import client.utils.ServerUtils;
import commons.Event;
import commons.Participant;
import commons.finance.Expense;
import javafx.event.ActionEvent;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

public class PieChartCtrlTest {

    private PieChartCtrl pieChartCtrl;
    private ServerUtils serverUtilsMock;
    private MainCtrl mainCtrlMock;

    @BeforeEach
    void setUp() {
        serverUtilsMock = mock(ServerUtils.class);
        mainCtrlMock = mock(MainCtrl.class);
        pieChartCtrl = new PieChartCtrl(serverUtilsMock, mainCtrlMock);
    }
    @Test
    void testCreateChart() {
        Participant p = new Participant();
        List<Participant> ps = List.of(p);
        List<Expense> expenses = Arrays.asList(
                new Expense(40D, p, LocalDate.of(2002, 12,12), ps, "bread", "Food"),
                new Expense(40D, p, LocalDate.of(2002, 12,12), ps, "plane", "Travel"),
                new Expense(40D, p, LocalDate.of(2002, 12,12), ps, "hotel", "Booking"),
                new Expense(40D, p, LocalDate.of(2002, 12,12), ps, "butter", "Food"),
                new Expense(40D, p, LocalDate.of(2002, 12,12), ps)
        );
        // Mock the bundle to return "Other" when getString("other") is called
        ResourceBundle bundleMock = mock(ResourceBundle.class);
        when(bundleMock.getString("other")).thenReturn("Other");


        // Call the method under test
        Map<String, Double> result = pieChartCtrl.categoryMap(expenses);

        // Verify the result
        assertEquals(4, result.size()); // Four different categories
        assertEquals(80.0, result.get("Food")); // Total of 3 expenses with "Food" category
        assertEquals(40.0, result.get("Travel")); // Total of 1 expense with "Travel" category
        assertEquals(40.0, result.get("Booking")); // Total of 1 expense with "Booking" category
        //assertEquals(40.0, result.get("Other")); // Total of 1 expense with null category (mapped to "Other")

    }
}