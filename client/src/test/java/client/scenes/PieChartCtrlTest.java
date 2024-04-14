package client.scenes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import client.utils.ServerUtils;
import commons.Participant;
import commons.finance.Expense;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

public class PieChartCtrlTest {

    private PieChartCtrl pieChartCtrl;

    @BeforeEach
    void setUp() {
        ServerUtils serverUtilsMock = mock(ServerUtils.class);
        MainCtrl mainCtrlMock = mock(MainCtrl.class);
        pieChartCtrl = new PieChartCtrl(serverUtilsMock, mainCtrlMock);
    }
    @Test
    void testCreateChart() {
        Participant p = new Participant();
        List<Participant> ps = List.of(p);

        //Creating a Date from the specified time
        Calendar calendar = Calendar.getInstance();
        calendar.set(2002, Calendar.DECEMBER, 12);
        Date date = calendar.getTime();

        List<Expense> expenses = Arrays.asList(
                new Expense(40D, p, date, ps, "bread", "Food"),
                new Expense(40D, p, date, ps, "plane", "Travel"),
                new Expense(40D, p, date, ps, "hotel", "Booking"),
                new Expense(40D, p, date, ps, "butter", "Food"),
                new Expense(40D, p, date, ps)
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