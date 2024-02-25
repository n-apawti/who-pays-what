package commons.finance;

import commons.Participant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TransferTest {
    Participant participant1;
    Money money1;
    Transfer transfer1;
    @BeforeEach
    void setUp() {
        participant1 = new Participant("Luca", "tompea@gmail.com", "RO123456789", "INGB123456789");
        money1 = new Money(100, CurrencyEnum.EUR);
        transfer1 = new Transfer(money1, participant1, LocalDate.now(), ExpenseTypeEnum.FOOD, participant1);
    }
    @Test
    void getMoney() {
        assertEquals(money1, transfer1.getMoney());
    }
    @Test
    void setMoney(){
        Money money2 = new Money(200, CurrencyEnum.EUR);
        transfer1.setMoney(money2);
        assertEquals(money2, transfer1.getMoney());
    }
    @Test
    void getPayer(){
        assertEquals(participant1, transfer1.getPayer());
    }
    @Test
    void setPayer() {
        Participant participant2 = new Participant("Andrei", "andrei@gmail.com", "RO987654321", "INGB987654321");
        transfer1.setPayer(participant2);
        assertEquals(participant2, transfer1.getPayer());
    }
    @Test
    void getDate() {
        assertEquals(LocalDate.now(), transfer1.getDate());
    }
    @Test
    void setDate() {
        LocalDate date = LocalDate.of(2021, 12, 12);
        transfer1.setDate(date);
        assertEquals(date, transfer1.getDate());
    }
    @Test
    void getType() {
        assertEquals(ExpenseTypeEnum.FOOD, transfer1.getType());
    }
    @Test
    void setType() {
        transfer1.setType(ExpenseTypeEnum.TRAVEL);
        assertEquals(ExpenseTypeEnum.TRAVEL, transfer1.getType());
    }
    @Test
    void getReceiver() {
        assertEquals(participant1, transfer1.getReceiver());
    }

    @Test
    void setReceiver() {
        Participant participant2 = new Participant("Andrei", "andrei@gmail.com", "RO987654321", "INGB987654321");
        transfer1.setReceiver(participant2);
        assertEquals(participant2, transfer1.getReceiver());
    }

    @Test
    void testEquals() {
        Transfer transfer2 = new Transfer(money1, participant1, LocalDate.now(), ExpenseTypeEnum.FOOD, participant1);
        assertEquals(transfer1, transfer2);
    }

    @Test
    void testNotEquals() {
        Participant participant2 = new Participant("viggo1", "viggo1@gmail.com", "NL99BANK0123456789", "ABNANL2A");
        Participant receiver1 = new Participant("viggo2", "viggo2@gmail.com", "NL11BANK9876543210", "ABNANL2A");
        Transfer transfer2 = new Transfer(new Money(200, CurrencyEnum.DOLLAR), participant2, LocalDate.now().plusDays(3),
                ExpenseTypeEnum.TRAVEL, receiver1);
        assertNotEquals(transfer1, transfer2);
    }

    @Test
    void testHashCode() {
        Transfer transfer2 = new Transfer(money1, participant1, LocalDate.now(), ExpenseTypeEnum.FOOD, participant1);
        assertEquals(transfer1.hashCode(), transfer2.hashCode());
    }

    @Test
    void testToString() {
        Transfer transfer2 = new Transfer(money1, participant1,
                LocalDate.of(2021, 12, 12),
                ExpenseTypeEnum.FOOD, participant1);
        assertEquals("Transfer{receiver=Participant{name='Luca', email='tompea@gmail.com', " +
                "iban='RO123456789', bic='INGB123456789'}, money=€100.0, " +
                "payer=Participant{name='Luca', email='tompea@gmail.com', iban='RO123456789', bic='INGB123456789'}, " +
                "date=2021-12-12, type=FOOD}", transfer2.toString());
    }
}