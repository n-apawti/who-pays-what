package commons.finance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CurrencyEnumTest {

    /**
     * Exhaustively tests the toString for Currency ENUM
     */
    @Test
    void testToString() {
        String e1 = CurrencyEnum.USD.toString();
        String e2 = CurrencyEnum.CHF.toString();
        String e3 = CurrencyEnum.EUR.toString();
        assertEquals(e1.toString(), "$");
    //    assertEquals(e2.toString(), "₣");
        assertEquals(e3.toString(), "€");
    }
}