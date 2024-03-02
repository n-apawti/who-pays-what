package commons;

import commons.finance.Expense;
import commons.finance.Money;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EventTest {
    //instantiating
    Event ev1 = new Event("Bowling");
    Event ev2 = new Event("Vacation");
    Event ev3 = new Event("Picknick");
    Participant p1 = new Participant("p1", "p1.participant@gmail.com", "NL01INGB0123456789", "INGBNL1U");
    Participant p2 = new Participant("p2", "p2.participant@gmail.com", "NL02INGB0123456789", "INGBNL2U");
    Participant p3 = new Participant("p3", "p3.participant@gmail.com", "NL03INGB0123456789", "INGBNL3U");
    @Test
    void getEventName() {
        assertEquals(ev1.getEventName(), "Bowling");
        assertNotEquals(ev2.getEventName(), ev3.getEventName());
    }

    @Test
    void getInviteCode() {
    }

    @Test
    void getParticipants() {
    }

    @Test
    void getExpenses() {

    }

    @Test
    void addExpense() {
    }

    @Test
    void removeExpense() {
    }

    @Test
    void setExpenses() {
    }

    @Test
    void setEventName() {
        ev1.setEventName("Disco");
        assertEquals(ev1.getEventName(), "Disco");
        ev2.setEventName("disco");
        assertNotEquals(ev1.getEventName(), ev3.getEventName());
    }

    @Test
    void addParticipant() {
    }

    @Test
    void removeParticipant() {
    }

    @Test
    void setParticipants() {
    }

    @Test
    void individualExpensesMade() {
    }

    @Test
    void individualAllExpenses() {
    }

    @Test
    void calculateTotalExpense() {
    }

    @Test
    void calculateIndividualExpenses() {
    }

    @Test
    void setInviteCode() {
    }

    @Test
    void calculateBalances() {
    }

    @Test
    void testEquals() {
    }

    @Test
    void testHashCode() {
    }
}