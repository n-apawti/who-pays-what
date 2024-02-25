package commons.finance;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MoneyTest {

    Money money1;
    @BeforeEach
    void setUp() {
        money1 = new Money(100, CurrencyEnum.EUR);
    }

    @Test
    void getAmount() {
        assertEquals(100, money1.getAmount());
    }

    @Test
    void setAmount() {
        money1.setAmount(200);
        assertEquals(200, money1.getAmount());
    }

    @Test
    void getCurrency() {
        assertEquals(CurrencyEnum.EUR, money1.getCurrency());
    }

    @Test
    void setCurrency() {
        money1.setCurrency(CurrencyEnum.DOLLAR);
        assertEquals(CurrencyEnum.DOLLAR, money1.getCurrency());
    }

    @Test
    void testEquals() {
        Money money2 = new Money(100, CurrencyEnum.EUR);
        assertEquals(money1, money2);
    }

    @Test
    void testNotEquals() {
        Money money2 = new Money(200, CurrencyEnum.DOLLAR);
        assertNotEquals(money1, money2);
    }

    @Test
    void testHashCode() {
        Money money2 = new Money(100, CurrencyEnum.EUR);
        assertEquals(money1.hashCode(), money2.hashCode());
    }

    @Test
    void testToString() {
        assertEquals("€100.0", money1.toString());
    }
}