package client.scenes;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import client.utils.ServerUtils;

import commons.Participant;
import commons.finance.Expense;
import javafx.event.ActionEvent;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


public class DebtElementCtrlTest {

    private DebtElementCtrl debtElementCtrl;
    private ServerUtils serverUtilsMock;
    private MainCtrl mainCtrlMock;

    @BeforeEach
    void setUp() {
        serverUtilsMock = mock(ServerUtils.class);
        mainCtrlMock = mock(MainCtrl.class);
        debtElementCtrl = new DebtElementCtrl();
        debtElementCtrl.setServer(serverUtilsMock);
        debtElementCtrl.setMainCtrl(mainCtrlMock);
    }

    @Test
    void testSettleDebt() {
        Participant participant1 = new Participant();
        Participant participant2 = new Participant();
        participant2.setName("Participant 2");


        debtElementCtrl.setParticipant1(participant1);
        debtElementCtrl.setParticipant2(participant2);
        debtElementCtrl.setDebt(10.0);
        Expense transfer = debtElementCtrl.settleDebt(new ActionEvent());

        assertEquals(10.0, transfer.getEuroCents());
        assertEquals(participant1, transfer.getPayer());
    }

    @Test
    void testTransferCreation() {
        Participant participant1 = new Participant();
        Participant participant2 = new Participant();

        debtElementCtrl.setParticipant1(participant1);
        debtElementCtrl.setParticipant2(participant2);
        debtElementCtrl.setDebt(0);
        Expense transfer = debtElementCtrl.settleDebt(new ActionEvent());

        assertEquals(0, transfer.getEuroCents());
        assertTrue(transfer.isTransfer());
    }
}