package client.scenes;

import commons.Event;
import commons.Participant;
import commons.finance.Expense;
import javafx.scene.text.Text;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EventCtrlTest {
    private EventCtrl eventCtrl;
    private Label mock = new Label();

    //instatiating
    Event ev1 = new Event("Feestje");
    Event ev2 = new Event("Disco");
    Participant l = new Participant("Lars", "abc@gmail.com", "NL05BANK1234567890", "bic012345");
    Participant z = new Participant("Zev", "abc@gmail.com", "NL05BANK1234567890", "bic012345");
    Participant m = new Participant("Mert", "abc@gmail.com", "NL05BANK1234567890", "bic012345");
    Expense ex1 = new Expense(20.00, l, LocalDate.of(2024,3,20), List.of(l,z,m));
    Expense ex2 = new Expense(30.00, l, LocalDate.of(2024,3,20), List.of(z,m));
    Expense ex3 = new Expense(45.00, m, LocalDate.of(2024,3,20), List.of(z,m));


    @Test
    public void testTotalExpensesText() {
        ev1.addExpense(ex1);
        ev1.addExpense(ex2);
        mock.setText(Long.toString(ev1.calculateTotalExpense()));
        assertEquals(String.valueOf(50), mock.getText(), "Total expenses text should match the expected value");
        ev2.addExpense(ex3);
        ev2.addExpense(ex2);
        mock.setText(Long.toString(ev2.calculateTotalExpense()));
        assertEquals(String.valueOf(75), mock.getText(), "Total expenses text should match the expected value");
        ev2.removeExpense(ex3);
        mock.setText(Long.toString(ev2.calculateTotalExpense()));
        assertEquals(String.valueOf(30), mock.getText(), "Total expenses text should match the expected value");
    }
}
