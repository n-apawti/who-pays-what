package client.scenes;

import client.utils.ServerUtils;
import commons.Participant;
import commons.finance.Expense;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

public class OpenDebtsCtrlTest {

    private OpenDebtsCtrl openDebtsCtrl;
    private ServerUtils serverUtilsMock;
    private MainCtrl mainCtrlMock;

    @BeforeEach
    void setUp() {
        serverUtilsMock = mock(ServerUtils.class);
        mainCtrlMock = mock(MainCtrl.class);
        openDebtsCtrl = new OpenDebtsCtrl(serverUtilsMock, mainCtrlMock);
    }

    @Test
    public void calculateDebtsTest() {
        Participant participant1 = new Participant("test", "test@mail.com", "testIban", "testBic");
        Participant participant2 = new Participant("test2", "test2@mail.com", "test2Iban", "test2Bic");
        participant1.setId(1L);
        participant2.setId(2L);
        Expense e = new Expense(800d, participant1, LocalDate.now(), List.of(participant2));
        List<Expense> debtExpenses = List.of(e);

        Map<List<Long>, Double> debts = openDebtsCtrl.calculateDebts(debtExpenses);
        List<Long> ids = Arrays.asList(1L, 2L);
        assertEquals(1, debts.size());
        assertTrue(debts.containsKey(ids));
        assertTrue(debts.values().contains(800d));

    }
}
