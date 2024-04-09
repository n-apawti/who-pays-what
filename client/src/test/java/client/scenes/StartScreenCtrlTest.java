//package client.scenes;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//import static org.powermock.api.mockito.PowerMockito.whenNew;
//
//import client.scenes.MainCtrl;
//import client.scenes.StartScreenCtrl;
//import client.utils.ServerConfig;
//import client.utils.ServerUtils;
//import commons.Event;
//import javafx.collections.FXCollections;
//import javafx.collections.ObservableList;
//import javafx.event.ActionEvent;
//import javafx.event.EventHandler;
//import javafx.fxml.JavaFXBuilderFactory;
//import javafx.scene.control.*;
//import javafx.scene.input.KeyCode;
//import javafx.scene.input.KeyEvent;
//import javafx.scene.input.MouseEvent;
//import javafx.stage.Stage;
//import org.junit.jupiter.api.AfterEach;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.io.File;
//import java.io.FileOutputStream;
//import java.io.OutputStreamWriter;
//import java.io.Writer;
//import java.lang.reflect.Field;
//import java.nio.file.Files;
//import java.nio.file.Paths;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Properties;
//import java.util.ResourceBundle;
//
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.testfx.framework.junit5.ApplicationTest;
//
//import javax.swing.text.LabelView;
//
//public class StartScreenCtrlTest extends ApplicationTest {
//
//    private StartScreenCtrl startScreenCtrl;
//    private ServerUtils mockServer;
//    private MainCtrl mockMainCtrl;
//    private ServerConfig mockServerConfig;
//    private ServerConfig config;
//
//    @Mock
//    private ListView<String> mockRecentEventsListView;
//
//    @Mock
//    private TextField mockCreateTextField;
//
//    @Mock
//    private TextField mockJoinTextField;
//
//
//    @BeforeEach
//    void setUp() {
//        mockServer = mock(ServerUtils.class);
//        mockMainCtrl = mock(MainCtrl.class);
//        mockServerConfig = mock(ServerConfig.class);
//        startScreenCtrl = new StartScreenCtrl(mockServer, mockMainCtrl, mockServerConfig);
//        config = new ServerConfig();
//    }
//
//
//    @Test
//    void testNavigateToEventPage() {
//        String selectedEvent = "Selected Event";
//        startScreenCtrl.navigateToEventPage(selectedEvent);
//        verify(mockMainCtrl, times(1)).setEventCode(selectedEvent);
//        verify(mockMainCtrl, times(1)).showEventScreen();
//    }
//    @Test
//    public void testGetRecentEvents() {
//        // Create a mock ServerUtils object
//
//
//        // Stub the behavior of serverUtils.getEvent() method
//        when(mockServer.getEvent(anyString())).thenReturn(new Event("TestEvent"));
//
//        // Test the method
//        assertEquals(6, startScreenCtrl.getRecentEvents().size());
//    }
//
//    @Test
//    public void testHandleCreateClickWithNonEmptyText() {
//        ContactDetailsCtrl mockContactDetailsCtrl = mock(ContactDetailsCtrl.class);
//
//        // Stub the getContactDetailsCtrl() method of mockMainCtrl to return the mockContactDetailsCtrl
//        when(mockMainCtrl.getContactDetailsCtrl()).thenReturn(mockContactDetailsCtrl);
//
//        // Given
//        TextField textField = new TextField("Non-empty text");
//        Label createWarning = new Label();
//
//        startScreenCtrl.setCreateTextField(textField);
//        startScreenCtrl.setCreateWarning(createWarning);
//
//        // When
//        startScreenCtrl.handleCreateClick(null);
//
//        // Then
//        assertTrue(createWarning.isVisible());
//    }
//
//    @Test
//    public void testHandleCreateClickWithEmptyText() {
//        // Given
//        TextField textField = new TextField("");
//        Label createWarning = new Label();
//
//        startScreenCtrl.setCreateTextField(textField);
//        startScreenCtrl.setCreateWarning(createWarning);
//
//        // When
//        startScreenCtrl.handleCreateClick(null);
//
//        // Then
//        assertTrue(createWarning.isVisible());
//    }
//
//    @Test
//    void testCheckEmptyStringWithEmptyString() {
//        assertTrue(startScreenCtrl.checkEmptyString(""));
//    }
//
//    @Test
//    void testCheckEmptyStringWithNonEmptyString() {
//        assertFalse(startScreenCtrl.checkEmptyString("Some text"));
//    }
//
////    @Test
////    void testWriteConfigEvents() {
////        // Mock the ServerConfig object
////
////
////        String actualLanguage = config.getLanguage();
////        String actualCurrency = config.getCurrency();
////        String actualColorScheme = config.getColorScheme();
////        String actualServer = config.getServer();
////        List<String> actualEventCodes = config.getEventCodes();
////
////        when(mockServerConfig.getLanguage()).thenReturn(actualLanguage);
////        when(mockServerConfig.getCurrency()).thenReturn(actualCurrency);
////        when(mockServerConfig.getColorScheme()).thenReturn(actualColorScheme);
////        when(mockServerConfig.getServer()).thenReturn(actualServer);
////        when(mockServerConfig.getEventCodes()).thenReturn(actualEventCodes);
////
////        // Create an event
////        Event event = new Event("testEvent");
////        event.setInviteCode(actualEventCodes.get(0));
////
////        // Call the method to be tested
////
////        startScreenCtrl.writeConfigEvents(event);
////
////        // Verify that the properties were set correctly
////        verify(mockServerConfig).getLanguage();
////        verify(mockServerConfig).getCurrency();
////        verify(mockServerConfig).getColorScheme();
////        verify(mockServerConfig).getServer();
////        verify(mockServerConfig, times(6)).getEventCodes();
////
////        // Verify that the properties were written to the config file
////        assertTrue(Files.exists(Paths.get("config.txt")));
////
////        // You can also read the file and check its contents if needed
////
////        Properties prop = new Properties();
//////        //Properties prop = new Properties();
////        try {
////            Writer writer2 = new OutputStreamWriter(new FileOutputStream("config.txt"), "UTF-8");
////            prop.setProperty("Language", actualLanguage);
////            prop.setProperty("Currency", actualCurrency);
////            prop.setProperty("ColorScheme", actualColorScheme);
////            prop.setProperty("splitty.server.url", actualServer);
////            prop.setProperty("EventCode1", actualEventCodes.get(0));
////            prop.setProperty("EventCode2", actualEventCodes.get(1));
////            prop.setProperty("EventCode3", actualEventCodes.get(2));
////            prop.setProperty("EventCode4", actualEventCodes.get(3));
////            prop.setProperty("EventCode5", actualEventCodes.get(4));
////            prop.setProperty("EventCode6", actualEventCodes.get(5));
////            prop.store(writer2, null);
////        } catch (Exception e) {
////            e.printStackTrace();
////        }
//////        startScreenCtrl.writeConfigEvents(event);
////
////
////    }
//
//
//    @Test
//    void testInitializeExtracted() {
//        // Mock dependencies
//        Label mockCreateWarning = mock(Label.class);
//        Label mockJoinEmptyWarning = mock(Label.class);
//        Label mockJoinInvalidWarning = mock(Label.class);
//        TextField mockCreateTextField = mock(TextField.class);
//        ListView<String> mockRecentEventsListView = mock(ListView.class);
//        TextField mockJoinTextField = mock(TextField.class);
//        Label validCridentialsMock = mock(Label.class);
//        Label invalidCridentialsMock = mock(Label.class);
//
//
//        //MainCtrl mockMainCtrl = mock(MainCtrl.class);
//
//
//        // Simulate recent events
//        List<Event> recentEventsList = new ArrayList<>();
//        Event event1 = new Event("Event 1");
//        event1.setInviteCode("InviteCode1");
//        Event event2 = new Event("Event 2");
//        event2.setInviteCode("InviteCode2");
//        recentEventsList.add(event1);
//        recentEventsList.add(event2);
//
//// Mock the ObservableList returned by getItems() method
//        // Mock the ObservableList returned by getItems() method
//        ObservableList<String> items = FXCollections.observableArrayList();
//        items.addAll("Event 1", "Event 2");
//        when(mockRecentEventsListView.getItems()).thenReturn(items);
//
//// Mock the behavior of other methods
//        when(mockRecentEventsListView.getSelectionModel()).thenReturn(mock(MultipleSelectionModel.class));
//        when(mockRecentEventsListView.getSelectionModel().getSelectedIndex()).thenReturn(0);
//
//
//     //   when(mockRecentEventsListView.getSelectionModel().getSelectedIndex()).thenReturn(0);
//
//        // Mock the OnKeyPressed event handler for createTextField
//        EventHandler mockCreateTextFieldHandler = mock(EventHandler.class);
//        when(mockCreateTextField.getOnKeyPressed()).thenReturn(mockCreateTextFieldHandler);
//
//// Mock the OnKeyPressed event handler for joinTextField
//        EventHandler mockJoinTextFieldHandler = mock(EventHandler.class);
//        when(mockJoinTextField.getOnKeyPressed()).thenReturn(mockJoinTextFieldHandler);
//
//// Mock the OnKeyPressed event handler for recentEventsListView
//        EventHandler mockRecentEventsListViewHandler = mock(EventHandler.class);
//        when(mockRecentEventsListView.getOnKeyPressed()).thenReturn(mockRecentEventsListViewHandler);
//        // Initialize StartScreenCtrl and call the method to be tested
//      //  StartScreenCtrl startScreenCtrl = new StartScreenCtrl(null, mockMainCtrl, null);
//
//        startScreenCtrl.intializeExtracted(mockCreateWarning, mockCreateTextField, mockJoinEmptyWarning, mockJoinInvalidWarning, mockRecentEventsListView, mockJoinTextField, validCridentialsMock, invalidCridentialsMock);
//
//        // Verify that recent events are added to the ListView
//      //  verify(mockRecentEventsListView).getItems().addAll("Event 1", "Event 2");
//
//        // Simulate pressing ENTER key on createTextField
//        verify(mockCreateTextField).setOnKeyPressed(any());
//        verify(mockCreateTextField).setOnKeyPressed(any());
//        verify(mockCreateTextField).setOnKeyPressed(any());
//        verify(mockCreateTextField).setOnKeyPressed(any());
//        verify(mockCreateTextField).setOnKeyPressed(any());
//
//        // Simulate pressing ENTER key on joinTextField
//       // verify(mockJoinEmptyWarning).setVisible(false);
//        //verify(mockJoinInvalidWarning).setVisible(false);
//
//        // Simulate pressing ENTER key on recentEventsListView
//        verify(mockRecentEventsListView).setOnKeyPressed(any());
//        verify(mockRecentEventsListView).setOnKeyPressed(any());
//        verify(mockRecentEventsListView).setOnKeyPressed(any());
//        verify(mockRecentEventsListView).setOnKeyPressed(any());
//    }
//
////    @Test
////    public void testUpdateLanguage() {
////        // Create mock UI elements
////        Button mockCreateButton = mock(Button.class);
////        Button mockJoinButton = mock(Button.class);
////        Button mockAdminButton = mock(Button.class);
////        Button mockSettingsButton = mock(Button.class);
////        TextField mockCreateTextField = mock(TextField.class);
////        TextField mockJoinTextField = mock(TextField.class);
////        Label mockCreateWarning = mock(Label.class);
////        Label mockJoinEmptyWarning = mock(Label.class);
////        Label mockJoinInvalidWarning = mock(Label.class);
////        Label validCridentialsMock = mock(Label.class);
////        Label invalidCridentialsMock = mock(Label.class);
////        Button testCridentialsMock = mock(Button.class);
////        ResourceBundle mockResourceBundle = mock(ResourceBundle.class);
////        when(mockResourceBundle.getString("createButton")).thenReturn("createButton");
////        when(mockResourceBundle.getString("joinButton")).thenReturn("joinButton");
////        when(mockResourceBundle.getString("adminButton")).thenReturn("adminButton");
////        when(mockResourceBundle.getString("settingsButton")).thenReturn("settingsButton");
////        when(mockResourceBundle.getString("createTextField")).thenReturn("createText");
////        when(mockResourceBundle.getString("joinTextField")).thenReturn("TextField");
////        when(mockResourceBundle.getString("createWarning")).thenReturn("create Warning");
////        when(mockResourceBundle.getString("joinEmptyWarning")).thenReturn("joinEmptyWarning");
////        when(mockResourceBundle.getString("joinInvalidWarning")).thenReturn("joinInvalidWarning");
////        when(mockResourceBundle.getString("validCridentials")).thenReturn("validCridentials");
////        when(mockResourceBundle.getString("invalidCridentials")).thenReturn("invalidCridentials");
////        when(mockResourceBundle.getString("testCridentials")).thenReturn("testCridentials");
////
////
////        // Invoke updateLanguage with the mock ResourceBundle
////        startScreenCtrl.updateLanguageLogic(mockCreateButton, mockJoinButton, mockAdminButton, mockSettingsButton, mockCreateTextField, mockJoinTextField, mockCreateWarning, mockJoinEmptyWarning, mockJoinInvalidWarning, mockResourceBundle, validCridentialsMock, invalidCridentialsMock, testCridentialsMock);
////
////        // Verify that each UI element has been updated with the correct translation
////        verify(mockCreateButton).setText("createButton");
////        verify(mockJoinButton).setText("joinButton");
////        verify(mockAdminButton).setText("adminButton");
////        verify(mockSettingsButton).setText("settingsButton");
////        verify(mockCreateTextField).setPromptText("createText");
////        verify(mockJoinTextField).setPromptText("TextField");
////        verify(mockCreateWarning).setText("create Warning");
////        verify(mockJoinEmptyWarning).setText("joinEmptyWarning");
////        verify(mockJoinInvalidWarning).setText("joinInvalidWarning");
////        verify(validCridentialsMock).setText("validCridentials");
////        verify(invalidCridentialsMock).setText("invalidCridentials");
////        verify(testCridentialsMock).setText("testCridentials");
////        // Repeat this for other UI elements
////    }
//
//    @Test
//    public void testRefreshLogic() {
//        // Mock objects
//        List<Event> recentEventsList = new ArrayList<>();
//        ListView<String> recentEventsListView = mock(ListView.class);
//        TextField createTextField = mock(TextField.class);
//        TextField joinTextField = mock(TextField.class);
//        Label createWarning = mock(Label.class);
//        Label joinEmptyWarning = mock(Label.class);
//        Label joinInvalidWarning = mock(Label.class);
//        List<Event> recentEventsNew = new ArrayList<>();
//        Label validCridentialsMock = mock(Label.class);
//        Label invalidCridentialsMock = mock(Label.class);
//
//        // Mock behavior of recentEventsListView
//       // ObservableList<String> items = FXCollections.observableArrayList();
//        when(recentEventsListView.getItems()).thenReturn(mock(ObservableList.class));
//        when(createTextField.getScene()).thenReturn(mock(javafx.scene.Scene.class));
//        when(joinTextField.getScene()).thenReturn(mock(javafx.scene.Scene.class));
//
//
//
//        // Call the method under test
//        startScreenCtrl.refreshLogic(
//                recentEventsList, recentEventsListView, createTextField, joinTextField,
//                createWarning, joinEmptyWarning, joinInvalidWarning, recentEventsNew, validCridentialsMock, invalidCridentialsMock
//        );
//
//        // Verify interactions
//        verify(recentEventsListView.getItems()).clear();
//        verify(recentEventsListView.getItems()).addAll(Mockito.anyList());
//        verify(createTextField).setText("");
//        verify(joinTextField).setText("");
//        verify(createWarning).setVisible(false);
//        verify(joinEmptyWarning).setVisible(false);
//        verify(joinInvalidWarning).setVisible(false);
//
//
//        // Verify event handler registration
//        verify(createTextField.getScene()).addEventHandler(eq(KeyEvent.KEY_PRESSED), any());
//        verify(joinTextField.getScene()).addEventHandler(eq(KeyEvent.KEY_PRESSED), any());
//    }
//
//    @Test
//    public void handleSelectionLogicTest() {
//        MouseEvent mouseEvent = mock(MouseEvent.class);
//        ListView<String> listView = mock(ListView.class);
//        List<Event> recentEventsList = new ArrayList<>();
//        Event event1 = new Event("Event 1");
//        event1.setInviteCode("InviteCode1");
//        recentEventsList.add(event1);
//
//        when(mouseEvent.getClickCount()).thenReturn(1);
//        when(listView.getSelectionModel()).thenReturn(mock(MultipleSelectionModel.class));
//        when(listView.getSelectionModel().getSelectedItem()).thenReturn("Event 1");
//        when(listView.getSelectionModel().getSelectedIndex()).thenReturn(0);
//        startScreenCtrl.handleEventSelectionLogic(mouseEvent, listView, recentEventsList);
//        verify(listView.getSelectionModel()).getSelectedItem();
//        verify(listView.getSelectionModel()).getSelectedIndex();
//        verify(mockMainCtrl).setEventCode("InviteCode1");
//        verify(mockMainCtrl).showEventScreen();
//
//    }
//
//    @Test
//    public void handleSelectionErrorTest() {
//        MouseEvent mouseEvent = mock(MouseEvent.class);
//        ListView<String> listView = mock(ListView.class);
//        List<Event> recentEventsList = new ArrayList<>();
//        Event event1 = new Event("Event 1");
//        event1.setInviteCode("InviteCode1");
//        recentEventsList.add(event1);
//        when(mouseEvent.getClickCount()).thenThrow(new RuntimeException());
//        startScreenCtrl.handleEventSelectionLogic(mouseEvent, listView, recentEventsList);
//    }
//
//    @Test
//    public void testHandleJoinClickLogic() {
//        // Mock objects
//        TextField joinTextField = mock(TextField.class);
//        Label joinInvalidWarning = mock(Label.class);
//        Label joinEmptyWarning = mock(Label.class);
//        ListView<String> recentEventsListView = mock(ListView.class);
//
//        // Set up test scenario
//        when(joinTextField.getText()).thenReturn(""); // Empty text
//
//        // Call the method under test
//        startScreenCtrl.handleJoinClickLogic(joinTextField, joinInvalidWarning, joinEmptyWarning, recentEventsListView);
//
//        // Verify behavior
//        verify(joinInvalidWarning).setVisible(false); // Make sure joinInvalidWarning is not touched
//        verify(joinEmptyWarning).setVisible(true); // Make sure joinEmptyWarning is set to visible
//
//        // Reset the mocks for the next test
//        reset(joinInvalidWarning, joinEmptyWarning);
//        Event event1 = new Event("Event 1");
//        event1.setInviteCode("InviteCode1");
//
//        // Set up test scenario
//        when(joinTextField.getText()).thenReturn("Some non-empty text");
//        when(mockServer.getEvent(anyString())).thenReturn(event1); // Invalid event code
//        when(recentEventsListView.getSelectionModel()).thenReturn(mock(MultipleSelectionModel.class));
//        when(recentEventsListView.getSelectionModel().getSelectedIndex()).thenReturn(0);
//        when(recentEventsListView.getItems()).thenReturn(FXCollections.observableArrayList("Event 1"));
//        // Call the method under test
//        startScreenCtrl.handleJoinClickLogic(joinTextField, joinInvalidWarning, joinEmptyWarning, recentEventsListView);
//
//        // Verify behavior
//        verify(joinEmptyWarning).setVisible(false); // Make sure joinEmptyWarning is not touched
//        verify(mockServer).getEvent("Some non-empty text");
//    }
//
//    @Test
//    public void handleSettingsTest() {
//        ActionEvent mouseEvent = mock(ActionEvent.class);
//        startScreenCtrl.handleSettings(mouseEvent);
//        verify(mockMainCtrl).showSettingsScreen();
//    }
//    @Test
//    public void handleAdminTest(){
//        ActionEvent mouseEvent = mock(ActionEvent.class);
//        startScreenCtrl.handleAdmin(mouseEvent);
//        verify(mockMainCtrl).showAdminPasswordScreen();
//    }
//
//    @Test
//    public void testSetEvent() {
//        // Create an Event object
//        Event event = new Event("Event Name");
//
//        startScreenCtrl.setEvent(event);
//
//        // Verify that the event name and code are set correctly
//        assertEquals("Event Name", event.getEventName());
//        }
//
//    @Test
//    public void testSetEventCode() {
//        // Create an Event object
//        Event event = new Event();
//
//        // Set the event code
//        startScreenCtrl.setEventCode("Event Code");
//
//    }
//
//    @Test
//    public void testSetEventName() {
//        // Create an Event object
//        Event event = new Event();
//
//        // Set the event name
//        startScreenCtrl.setEventName("Event Name");
//
//    }
//
//}