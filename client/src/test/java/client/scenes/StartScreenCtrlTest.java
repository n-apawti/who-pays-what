package client.scenes;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import client.scenes.MainCtrl;
import client.scenes.StartScreenCtrl;
import client.utils.ServerConfig;
import client.utils.ServerUtils;
import commons.Event;
import javafx.fxml.JavaFXBuilderFactory;
import javafx.scene.input.MouseEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javafx.scene.control.ListView;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;

public class StartScreenCtrlTest {

    private StartScreenCtrl startScreenCtrl;
    private ServerUtils mockServer;
    private MainCtrl mockMainCtrl;
    private ServerConfig mockServerConfig;

    @BeforeEach
    void setUp() {
        mockServer = mock(ServerUtils.class);
        mockMainCtrl = mock(MainCtrl.class);
        mockServerConfig = mock(ServerConfig.class);
        startScreenCtrl = new StartScreenCtrl(mockServer, mockMainCtrl, mockServerConfig);
    }

    @Test
    void testNavigateToEventPage() {
        String selectedEvent = "Selected Event";
        startScreenCtrl.navigateToEventPage(selectedEvent);
        verify(mockMainCtrl, times(1)).setEventCode(selectedEvent);
        verify(mockMainCtrl, times(1)).showEventScreen();
    }
}