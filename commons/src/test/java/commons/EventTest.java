package commons;

import commons.finance.Expense;
import commons.finance.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.rmi.NoSuchObjectException;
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

    //keep empty until decided how to do money
    @Test
    void getExpenses() {

    }

    //keep empty until decided how to do money
    @Test
    void addExpense() {
    }

    //keep empty until decided how to do money
    @Test
    void removeExpense() {
    }

    //keep empty until decided how to do money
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
        assertThrows(Exception.class, () -> {ev1.removeParticipant(p3);});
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
        ev1.setInviteCode("123456");
        assertEquals(ev1.getInviteCode(), "123456");
    }

    @Test
    void setInviteCodetoInvalidInput() {
        assertThrows(RuntimeException.class, () -> {ev2.setInviteCode("");});
    }

    @Test
    void calculateBalances() {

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