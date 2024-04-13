package commons.finance;

import commons.Participant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ExpenseTest {
    // valid participants
    private Participant p1, p2, p3, p4;
    private List<Participant> b1, b2;
    private Expense e1, e2;

    @BeforeEach
    public void setUp() {
        p1 = new Participant("John Doe", "johndoe@example.com", "NL91ABNA0417164300", "ABNANL2A", new HashMap<Long, Double>());
        p2 = new Participant("Alice", "alice@gmail.com", null, null, new HashMap<Long, Double>());
        p3 = new Participant("Bob", "bob@example.com", "DE89370400440532013000", null, new HashMap<Long, Double>());
        // Invalid participant
        p4 = new Participant("", "bob@example.com", "DE89370400440532013000", null, new HashMap<Long, Double>());

        // List of beneficiaries (valid, invalid)
        b1 = List.of(p2, p3);
        b2 = List.of(p2, p4);

        // Creating a Date from the specified time
        Calendar calendar = Calendar.getInstance();
        calendar.set(2020, Calendar.DECEMBER, 12);
        Date date1 = calendar.getTime();

        calendar.set(2020, Calendar.JANUARY, 12);
        Date date2 = calendar.getTime();

        // Valid expenses at start
        e1 = new Expense(2000, p1, date1, b1, "Party", "Drinks");
        e2 = new Expense(1550, p2, date2, b2, "Holiday", "Travel");
    }

    @Test
    void isValidExpense() {
        assertTrue(e1.isValidExpense());
        e1.setEuroCents(-2);
        assertFalse(e1.isValidExpense());
    }

    @Test
    void isValidMoney() {
        assertTrue(e1.isValidMoney(e1.getEuroCents()));
        e1.setEuroCents(-2000);
        assertFalse(e1.isValidMoney(e1.getEuroCents()));
    }

    @Test
    void isValidPayer() {
        assertTrue(p1.isValidParticipant());
        assertTrue(p2.isValidParticipant());
        assertTrue(p3.isValidParticipant());
        assertFalse(p4.isValidParticipant());
    }

    @Test
    void isValidDate() {
        assertTrue(e1.isValidDate());
        e1.setDate(null);
        assertFalse(e1.isValidDate());
    }

    @Test
    void isValidBeneficiaries() {
        assertTrue(e1.isValidBeneficiaries());
        e1.setBeneficiaries(b2);
        assertFalse(e1.isValidBeneficiaries());
    }

    @Test
    void getEuroCents() {
        assertEquals(e1.getEuroCents(), 2000);
        assertNotEquals(e2.getEuroCents(), 0);
    }

    @Test
    void setEuroCents() {
        e1.setEuroCents(0);
        assertEquals(e1.getEuroCents(),0);
    }

    @Test
    void getPayer() {
        assertNotEquals(e1.getPayer(), e2.getPayer());
        assertEquals(e1.getPayer(), p1);
    }

    @Test
    void setPayer() {
        e1.setPayer(p2);
        e1.setPayer(p4);
        assertEquals(e1.getPayer(), p4);
    }

    @Test
    void getDate() {
        //Creating a Date from the specified time
        Calendar calendar = Calendar.getInstance();
        calendar.set(2020, Calendar.DECEMBER, 12);
        Date date = calendar.getTime();

        assertEquals(e1.getDate(), date);
    }

    @Test
    void setDate() {
        //Creating a Date from the specified time
        Calendar calendar = Calendar.getInstance();
        calendar.set(2000, Calendar.FEBRUARY, 23);
        Date date = calendar.getTime();

        e1.setDate(date);
        assertEquals(e1.getDate(), date);
    }

    @Test
    void getBeneficiaries() {
        assertNotEquals(e1.getBeneficiaries(), e2.getBeneficiaries());
        assertEquals(e1.getBeneficiaries(), List.of(p2,p3));
    }

    @Test
    void setBeneficiaries() {
        e1.setBeneficiaries(null);
        assertNull(e1.getBeneficiaries());
        e1.setBeneficiaries(List.of(p4));
        assertEquals(e1.getBeneficiaries(),List.of(p4));
    }

    @Test
    void getDescription() {
        assertNotEquals(e1.getDescription(), e2.getDescription());
        assertEquals(e1.getDescription(), "Party");
        assertEquals(e2.getDescription(), "Holiday");
    }

    @Test
    void setDescription() {
        e1.setDescription(null);
        assertNull(e1.getDescription());
        e2.setDescription("-");
        assertEquals(e2.getDescription(), "-");
    }

    @Test
    void testEquals() {
        assertNotSame(e1, e2);
        e1=e2;
        assertEquals(e1,e2);
    }

    @Test
    void testHashCode() {
        // Creating a Date from the specified time
        Calendar calendar = Calendar.getInstance();
        calendar.set(2020, Calendar.DECEMBER, 12);
        Date date = calendar.getTime();

        assertNotEquals(e1.hashCode(), e2.hashCode());
        //assign exact same values
        Expense e3 = new Expense(2000, p1, date, b1, "Party");
        assertEquals(e1.hashCode(), e3.hashCode());
    }

    @Test
    void testToString() {
        assertNotEquals(e1.toString(), null);
    }

    @Test
    void getCategory() {
        assertEquals(e1.getCategory(), "Drinks");
        assertNotEquals(e2.getCategory(), e1.getCategory());
    }

    @Test
    void setCategory() {
        e1.setCategory("Travel");
        assertEquals(e1.getCategory(), e2.getCategory());
    }

    @Test
    void setTransfer() {
        e1.setTransfer(true);
        assertTrue(e1.isTransfer());
        e1.setTransfer(false);
        assertFalse(e1.isTransfer());
    }
}