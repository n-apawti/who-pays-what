package client.scenes;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


import client.utils.ServerConfig;
import client.utils.ServerUtils;

import commons.Event;

import javafx.event.ActionEvent;

import javafx.scene.control.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;



import org.mockito.Mock;

class StartScreenCtrlTest  {

    private StartScreenCtrl startScreenCtrl;
    private ServerUtils mockServer;
    private MainCtrl mockMainCtrl;
    private ServerConfig mockServerConfig;
    private ServerConfig config;

    @Mock
    private ListView<String> mockRecentEventsListView;

    @Mock
    private TextField mockCreateTextField;

    @Mock
    private TextField mockJoinTextField;




    @BeforeEach
    void setUp() {
        mockServer = mock(ServerUtils.class);
        mockMainCtrl = mock(MainCtrl.class);
        mockServerConfig = mock(ServerConfig.class);
        startScreenCtrl = new StartScreenCtrl(mockServer, mockMainCtrl, mockServerConfig);
        config = new ServerConfig();
    }


    @Test
    void testNavigateToEventPage() {
        String selectedEvent = "Selected Event";
        startScreenCtrl.navigateToEventPage(selectedEvent);
        verify(mockMainCtrl, times(1)).setEventCode(selectedEvent);
        verify(mockMainCtrl, times(1)).showEventScreen();
    }
    @Test
    public void testGetRecentEvents() {
        // Create a mock ServerUtils object


        // Stub the behavior of serverUtils.getEvent() method
        when(mockServer.getEvent(anyString())).thenReturn(new Event("TestEvent"));

        // Test the method
        assertEquals(6, startScreenCtrl.getRecentEvents().size());
    }

    @Test
    public void handleSettingsTest() {
        ActionEvent mouseEvent = mock(ActionEvent.class);
        startScreenCtrl.handleSettings(mouseEvent);
        verify(mockMainCtrl).showSettingsScreen();
    }
    @Test
    public void handleAdminTest(){
        ActionEvent mouseEvent = mock(ActionEvent.class);
        startScreenCtrl.handleAdmin(mouseEvent);
        verify(mockMainCtrl).showAdminPasswordScreen();
    }

    @Test
    public void testSetEvent() {
        // Create an Event object
        Event event = new Event("Event Name");

        startScreenCtrl.setEvent(event);

        // Verify that the event name and code are set correctly
        assertEquals("Event Name", event.getEventName());
        }

    @Test
    public void testSetEventCode() {
        // Create an Event object
        Event event = new Event();

        // Set the event code
        startScreenCtrl.setEventCode("Event Code");

    }

    @Test
    public void testSetEventName() {
        // Create an Event object
        Event event = new Event();

        // Set the event name
        startScreenCtrl.setEventName("Event Name");

    }

}