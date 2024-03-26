package client.scenes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.Mockito.*;

import client.scenes.DebtElementCtrl;
import client.scenes.MainCtrl;
import client.utils.ServerUtils;
import commons.Event;
import commons.Participant;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.ResourceBundle;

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
    void testRefresh() {
        // Create mock participants and event
        Participant participant1 = new Participant();
        participant1.setName("Participant 1");
        Participant participant2 = new Participant();
        participant2.setName("Participant 2");
        Event event = new Event();

        // Mock serverUtils behavior
        when(serverUtilsMock.getEvent(anyString())).thenReturn(event);

        // Set participants in debtElementCtrl
        debtElementCtrl.setParticipant1(participant1);
        debtElementCtrl.setParticipant2(participant2);

        // Call the method to be tested
        ResourceBundle bundle = ResourceBundle.getBundle("bundles.language");
        debtElementCtrl.refresh(bundle);
    }

    @Test
    void testSettleDebt() {
        // Set up necessary objects
        Participant participant1 = new Participant();
        Participant participant2 = new Participant();
        participant1.setDebts(new HashMap<>());
        participant2.setDebts(new HashMap<>());
        participant2.setName("Participant 2");

        participant1.getDebts().put(participant2.getName(), 10.0);

        // Set the participants in debtElementCtrl
        debtElementCtrl.setParticipant1(participant1);
        debtElementCtrl.setParticipant2(participant2);

        // Call the method to be tested
        debtElementCtrl.settleDebt(new ActionEvent());

        assertEquals(0.0, participant1.getDebts().get(participant2.getName()));
        assertEquals(0.0, participant2.getDebts().get(participant1.getName()));
    }
}