package commons;

import commons.finance.Expense;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.rmi.NoSuchObjectException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EventTest {
    //instantiating
    private Event ev1, ev2, ev3;
    private Participant p1, p2, p3;
    private Expense e1, e2, e3, e4;

    @BeforeEach
    public void setUp() {
        ev1 = new Event("Bowling");
        ev2 = new Event("Vacation");
        ev3 = new Event("Picknick");

        p1 = new Participant("p1", "p1.participant@gmail.com", "NL01INGB0123456789", "INGBNL1U");
        p2 = new Participant("p2", "p2.participant@gmail.com", "NL02INGB0123456789", "INGBNL2U");
        p3 = new Participant("p3", "p3.participant@gmail.com", "NL03INGB0123456789", "INGBNL3U");

        //Creating a Date from the specified time
        Calendar calendar = Calendar.getInstance();
        calendar.set(2020, Calendar.JANUARY, 8);
        Date date = calendar.getTime();

        e1 = new Expense(9900, p1, new Date(), List.of(p2, p3));
        e2 = new Expense(500, p1, date, List.of(p1, p2, p3));
        e3 = new Expense(3500, p2, date, List.of(p1, p3));
        e4 = new Expense(6900, p2, date, List.of(p1, p2));
    }
    @Test
    void getEventName() {
        assertEquals(ev1.getEventName(), "Bowling");
        assertNotEquals(ev2.getEventName(), ev3.getEventName());
    }

    @Test
    void getInviteCode() {
        assertNotNull(ev1.getInviteCode());
        assertNotEquals(ev1.getInviteCode(), ev2.getInviteCode());
        assertNotEquals(ev2.getInviteCode(), ev3.getInviteCode());
    }

    @Test
    void getParticipants() {
        ev1.addParticipant(p1);
        ev1.addParticipant(p2);
        ev2.addParticipant(p3);
        assertEquals(ev1.getParticipants(), List.of(p1, p2));
        assertEquals(ev2.getParticipants(), List.of(p3));
        assertEquals(ev3.getParticipants(), List.of());
    }

    @Test
    void getExpenses() {
        ev1.addExpense(e1);
        ev1.addExpense(e2);
        assertEquals(ev1.getExpenses(), List.of(e1, e2));
    }

    @Test
    void addExpense() {
        ev1.addExpense(e3);
        assertNotEquals(ev1.getExpenses(), ev2.getExpenses());
    }

    @Test
    void removeExpense() {
        ev1.addExpense(e3);
        ev1.removeExpense(e3);
        assertEquals(ev1.getExpenses(), ev2.getExpenses());
    }

    @Test
    void setExpenses() {
        ev1.setExpenses(List.of(e1, e2));
        assertEquals(ev1.getExpenses(), List.of(e1,e2));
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
        ev3.addParticipant(new Participant("Henk", "henk@gmail.com", "NL03INGB0123456789", "INGBNL3U"));
        assertFalse(ev3.addParticipant(new Participant("Henk", "henk2@gmail.com", "NL04INGB0123456789", "INGBNL4U")));
        assertTrue(ev3.addParticipant(new Participant("Jan", "jan@gmail.com", "NL05SNSB0123456789", "SNSB5U")));
    }

    @Test
    void removeParticipant() {
        ev1.addParticipant(p1);
        ev1.addParticipant(p2);
        try {
            ev1.removeParticipant(p1);
        } catch (NoSuchObjectException e) {
            throw new RuntimeException(e);
        }
        assertEquals(ev1.getParticipants(), List.of(p2));
    }

    @Test
    void removeNotExistentParticipant() {
        ev1.addParticipant(p2);
        assertThrows(Exception.class, () -> ev1.removeParticipant(p3));
    }

    @Test
    void setParticipants() {
        ev1.setParticipants(List.of(p1, p2, p3));
        ev2.setParticipants(List.of(p1, p3));
        assertNotEquals(ev1.getParticipants(), ev2.getParticipants());
        assertEquals(ev1.getParticipants(), List.of(p1, p2, p3));
        assertEquals(ev3.getParticipants(), List.of());
    }

    @Test
    void individualExpensesMade() {
        ev1.addExpense(e1);
        ev1.addExpense(e2);
        ev1.addExpense(e3);
        ev1.addExpense(e4);
        assertEquals(ev1.individualExpensesMade(p1), List.of(e1,e2));
        assertEquals(ev1.individualExpensesMade(p3), List.of());
        assertEquals(ev2.individualExpensesMade(p1), List.of());
    }

    @Test
    void individualAllExpenses() {
        // Creating a Date from the specified time
        Calendar calendar = Calendar.getInstance();
        calendar.set(2020, Calendar.JANUARY, 8);
        Date date = calendar.getTime();

        Expense e1 = new Expense(5000, p1, date, List.of(p2,p3));
        Expense e2 = new Expense(2500, p1, date, List.of(p1,p2,p3));
        Expense e3 = new Expense(2500, p2, date, List.of(p1,p3));
        Expense e4 = new Expense(2500, p2, date, List.of(p1,p2));
        ev1.addExpense(e1);
        ev1.addExpense(e2);
        ev1.addExpense(e3);
        ev1.addExpense(e4);
        assertEquals(ev1.individualAllExpenses(p1), List.of(e1,e2,e3,e4));
        assertEquals(ev1.individualAllExpenses(p3), List.of(e1,e2,e3));
    }

    @Test
    void calculateTotalExpense() {
        ev1.addExpense(e1);
        ev1.addExpense(e2);
        ev2.addExpense(e3);
        ev2.addExpense(e4);
        assertEquals(ev1.calculateTotalExpense(), ev2.calculateTotalExpense());
        assertEquals(ev1.calculateTotalExpense(), 10400L);
    }

    @Test
    void calculateIndividualExpenses() {
        ev1.addParticipant(p1);
        ev1.addParticipant(p2);
        ev1.addExpense(e4);
        assertTrue(ev1.calculateIndividualExpenses().containsValue(6900L));
    }

    @Test
    void setInviteCode() {
        ev1.setInviteCode("123456");
        assertEquals(ev1.getInviteCode(), "123456");
    }

    @Test
    void setInviteCodetoInvalidInput() {
        assertThrows(RuntimeException.class, () -> ev2.setInviteCode(""));
    }

    @Test
    void calculateBalances() {
        ev1.addParticipant(p1);
        ev1.addParticipant(p2);
        ev1.addExpense(e4);
        assertTrue(ev1.calculateBalances().containsValue(-3450L));
    }

    @Test
    void testEquals() {
        assertNotEquals(ev1, ev2);
        ev1 = ev2;
        assertEquals(ev1, ev2);
    }

    @Test
    void testHashCode() {
        assertNotEquals(ev1.hashCode(), ev2.hashCode());
        ev1 = ev2;
        assertEquals(ev1.hashCode(), ev2.hashCode());
    }
}