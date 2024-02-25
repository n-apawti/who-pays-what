package commons.finance;

import commons.Participant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExpenseTest {

    Participant participant1;
    Money money1;
    Expense expense1;
    List<Participant> beneficiaries = new ArrayList<>();
    @BeforeEach
    void setUp() {
        participant1 = new Participant("Luca", "tompea@gmail.com", "RO123456789", "INGB123456789");
        money1 = new Money(100, CurrencyEnum.EUR);
        beneficiaries.add(participant1);
        expense1 = new Expense(money1, participant1, LocalDate.now(), ExpenseTypeEnum.FOOD, beneficiaries);
    }
    @Test
    void getMoney() {
        assertEquals(money1, expense1.getMoney());
    }

    @Test
    void setMoney() {
        Money money2 = new Money(200, CurrencyEnum.EUR);
        expense1.setMoney(money2);
        assertEquals(money2, expense1.getMoney());
    }

    @Test
    void getPayer() {
        assertEquals(participant1, expense1.getPayer());
    }

    @Test
    void setPayer() {
        Participant participant2 = new Participant("Andrei", "andrei@gmail.com", "RO987654321", "INGB987654321");
        expense1.setPayer(participant2);
        assertEquals(participant2, expense1.getPayer());
    }

    @Test
    void getDate() {
        assertEquals(LocalDate.now(), expense1.getDate());
    }

    @Test
    void setDate() {
        LocalDate date = LocalDate.of(2021, 12, 12);
        expense1.setDate(date);
        assertEquals(date, expense1.getDate());
    }

    @Test
    void getType() {
        assertEquals(ExpenseTypeEnum.FOOD, expense1.getType());
    }

    @Test
    void setType() {
        expense1.setType(ExpenseTypeEnum.TRAVEL);
        assertEquals(ExpenseTypeEnum.TRAVEL, expense1.getType());
    }

    @Test
    void getBeneficiaries() {
        assertEquals(participant1, expense1.getBeneficiaries().getFirst());
    }

    @Test
    void setBeneficiaries() {
        List<Participant> beneficiaries = new ArrayList<>();
        Participant participant2 = new Participant("Andrei", "andrei@gmail.com", "RO987654321", "INGB987654321");
        beneficiaries.add(participant2);
        expense1.setBeneficiaries(beneficiaries);
        assertEquals(participant2, expense1.getBeneficiaries().getFirst());
    }

    @Test
    void testEquals() {
        Expense expense2 = new Expense(money1, participant1, LocalDate.now(), ExpenseTypeEnum.FOOD, expense1.getBeneficiaries());
        assertEquals(expense1, expense2);
    }

    @Test
    void testNotEquals() {
        Participant participant2 = new Participant("viggo", "viggo@gmail.com", "NL99BANK0123456789", "ABNANL2A");
        Expense expense2 = new Expense(new Money(200, CurrencyEnum.DOLLAR),
                participant2, LocalDate.now().plusDays(3), ExpenseTypeEnum.TRAVEL, expense1.getBeneficiaries());
        assertNotEquals(expense1, expense2);
    }

    @Test
    void testHashCode() {
        Expense expense2 = new Expense(money1, participant1, LocalDate.now(), ExpenseTypeEnum.FOOD, expense1.getBeneficiaries());
        assertEquals(expense1.hashCode(), expense2.hashCode());
    }

    @Test
    void testToString() {
        Expense expense = new Expense(money1, participant1,
                LocalDate.of(2021, 12, 12),
                ExpenseTypeEnum.FOOD, beneficiaries);
        assertEquals("Expenses{beneficiaries=[Participant{name='Luca', email='tompea@gmail.com'," +
                " iban='RO123456789', bic='INGB123456789'}], money=€100.0, " +
                "payer=Participant{name='Luca', email='tompea@gmail.com', iban='RO123456789', " +
                "bic='INGB123456789'}, date=2021-12-12, type=FOOD}", expense.toString());
    }
}