//package client.scenes;
//
//import client.utils.ServerUtils;
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.sun.javafx.application.PlatformImpl;
//import commons.Event;
//import javafx.application.Platform;
//import javafx.collections.FXCollections;
//import javafx.collections.ObservableList;
//import javafx.scene.Scene;
//import javafx.scene.control.*;
//import javafx.scene.layout.StackPane;
//import javafx.stage.FileChooser;
//import javafx.stage.Stage;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.Test;
//import org.mockito.ArgumentCaptor;
//import org.testfx.framework.junit5.ApplicationTest;
//
//import java.io.File;
//import java.io.FileNotFoundException;
//import java.io.IOException;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.*;
//import java.util.concurrent.TimeoutException;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertFalse;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//import static org.testfx.api.FxToolkit.registerPrimaryStage;
//
//public class AdminCtrlTest extends ApplicationTest {
//
//    private TableView<Event> tableView;
//    private TableColumn<Event, String> nameColumn;
//    private TableColumn<Event, LocalDate> dateColumn;
//    private TableColumn<Event, LocalDateTime> activityColumn;
//    private ObservableList<Event> events;
//    private AdminCtrl adminCtrl;
//    private ServerUtils serverUtils;
//    private MainCtrl mainCtrl;
//    private Button backButton;
//    private Button exportButton;
//    private Button importButton;
//    private Button deleteButton;
//    private ResourceBundle bundle;
//    private FileChooser fileChooser;
//    private ObjectMapper objectMapper;
//    private TableView.TableViewSelectionModel<Event> selectionModel;
//
//    @BeforeAll
//    public static void setupHeadlessMode() throws TimeoutException {
//        if (Boolean.getBoolean("headless")) {
//            System.setProperty("testfx.robot", "glass");
//            System.setProperty("testfx.headless", "true");
//            System.setProperty("prism.order", "sw");
//            System.setProperty("prism.text", "t2k");
//            System.setProperty("java.awt.headless", "true");
//        }
//      //  registerPrimaryStage();
//       // PlatformImpl.startup(() -> {}); // Start up JavaFX platform
//    }
//
//    @Override
//    public void start(Stage stage) {
//        mainCtrl = mock(MainCtrl.class);
//        serverUtils = mock(ServerUtils.class);
//        adminCtrl = new AdminCtrl(serverUtils, mainCtrl);
//        tableView = new TableView<>();
//        nameColumn = new TableColumn<>("Name");
//        dateColumn = new TableColumn<>("Date");
//        activityColumn = new TableColumn<>("Activity");
//        backButton = new Button("Back");
//        exportButton = new Button("Export");
//        importButton = new Button("Import");
//        deleteButton = new Button("Delete");
//        fileChooser = mock(FileChooser.class);
//        objectMapper = mock(ObjectMapper.class);
//        bundle = ResourceBundle.getBundle("bundles.language", Locale.ENGLISH);
//
//        tableView.getColumns().addAll(nameColumn, dateColumn, activityColumn);
//
//        StackPane root = new StackPane(tableView);
//        stage.setScene(new Scene(root, 400, 400));
//        //stage.show();
//    }
//
//    @Test
//    public void testInitializeLogic() {
//        // Initialize test data
//        Event event1 = new Event("Event 1");
//        Event event2 = new Event("Event 2");
//        events = FXCollections.observableArrayList(event1, event2);
//        when(serverUtils.getEvents()).thenReturn(List.of(event1, event2));
//
//        adminCtrl.initializeLogic(events, nameColumn, dateColumn, activityColumn, tableView, new Label(), new Label());
//
//        // Assertions
//        assertEquals(2, tableView.getItems().size());
//        assertTrue(tableView.getSelectionModel().getSelectionMode().equals(SelectionMode.MULTIPLE));
//        assertFalse(tableView.getItems().isEmpty());
//    }
//
//    @Test
//    public void testUpdateLanguageLogic(){
//
//        Platform.runLater(() -> {
//            adminCtrl.updateLanguageLogic(bundle, nameColumn, dateColumn, activityColumn, backButton, exportButton, importButton, deleteButton);
//
//            assertEquals("Event Name", nameColumn.getText());
//            assertEquals("Creation Date", dateColumn.getText());
//            assertEquals("Last Activity", activityColumn.getText());
//            assertEquals("Back", backButton.getText());
//            assertEquals("Export", exportButton.getText());
//            assertEquals("Import", importButton.getText());
//            assertEquals("Delete", deleteButton.getText());
//        });
//    }
//
//    @Test
//    public void testRefreshLogic(){
//        // Initialize test data
//        Event event1 = new Event("Event 1");
//        Event event2 = new Event("Event 2");
//        events = FXCollections.observableArrayList(event1, event2);
//        when(serverUtils.getEvents()).thenReturn(List.of(event1, event2));
//
//        adminCtrl.refreshLogic(events, nameColumn, dateColumn, activityColumn, tableView);
//
//        // Assertions
//        assertEquals(2, tableView.getItems().size());
//        assertTrue(tableView.getSelectionModel().getSelectionMode().equals(SelectionMode.MULTIPLE));
//        assertFalse(tableView.getItems().isEmpty());
//    }
//
//    @Test
//    public void testExportEventLogic() throws Exception {
//        Platform.runLater(() -> {
//        // Mock table selection
//        selectionModel = mock(TableView.TableViewSelectionModel.class);
//        Event selectedEvent = new Event("SelectedEvent");
//        when(selectionModel.getSelectedItem()).thenReturn(selectedEvent);
//
//        // Mock the TableView
//        tableView = mock(TableView.class);
//        when(tableView.getSelectionModel()).thenReturn(selectionModel);
//
//        // Mock file chooser
//        File chosenFile = new File("test.json");
//        when(fileChooser.showOpenDialog(any())).thenReturn(chosenFile);
//
//        // Mock object mapper behavior
//        String expectedJson = "{\"eventName\":\"SelectedEvent\",\"creationDate\":\"2024-03-21\",\"lastActivity\":\"2024-03-21T12:00:00\"}";
//            try {
//                when(objectMapper.writeValueAsString(any(Event.class))).thenReturn(expectedJson);
//            } catch (JsonProcessingException e) {
//                throw new RuntimeException(e);
//            }
//
//            // Run export logic
//        adminCtrl.exportEventLogic(bundle, tableView, fileChooser, objectMapper, events);
//
//        // Verify that file was written with expected JSON content
//            try {
//                verify(objectMapper).writeValueAsString(selectedEvent);
//            } catch (JsonProcessingException e) {
//                throw new RuntimeException(e);
//            }
//            try (Scanner scanner = new Scanner(chosenFile)) {
//            String actualJson = scanner.useDelimiter("\\A").next();
//            assertEquals(expectedJson, actualJson);
//        } catch (FileNotFoundException e) {
//                throw new RuntimeException(e);
//            }
//
//
//        });
//    }
//
//    @Test
//    public void testExportEventLogicWhenNoSelection() {
//        Platform.runLater(() -> {
//        // Mock the dependencies
//        ResourceBundle bundle = mock(ResourceBundle.class);
//        TableView<Event> table = mock(TableView.class);
//        ObservableList<Event> list = mock(ObservableList.class);
//        TableView.TableViewSelectionModel<Event> selectionModel = mock(TableView.TableViewSelectionModel.class);
//
//        // Configure the behavior of the table view selection model to return null for selected item
//        when(table.getSelectionModel()).thenReturn(selectionModel);
//        when(selectionModel.getSelectedItem()).thenReturn(null);
//
//        // Run the method
//        adminCtrl.exportEventLogic(bundle, table, fileChooser, objectMapper, list);
//
//        // Verify that the alert is displayed with the correct title and message
////            verify(alert).showAndWait();
//            verify(bundle).getString("noSelectionWarning");
//            verify(bundle).getString("noSelectionMessage");
//        });
//    }
//
//    @Test
//    public void testimportEventLogic(){
//        Platform.runLater(() -> {
//        File chosenFile = new File("test.json");
//        when(fileChooser.showOpenDialog(any())).thenReturn(chosenFile);
//        ObservableList<Event> list = mock(ObservableList.class);
//        adminCtrl.importEventLogic(bundle, fileChooser, list, objectMapper);
//        verify(fileChooser).showOpenDialog(any());
//
//        // Verify import logic when a file is chosen
//        Event importedEvent = new Event("ImportedEvent");
//            try {
//                when(objectMapper.readValue(chosenFile, Event.class)).thenReturn(importedEvent);
//            } catch (IOException e) {
//                throw new RuntimeException(e);
//            }
//
//            adminCtrl.importEventLogic(bundle, fileChooser, list, objectMapper);
//
//        // Verify that event is added to the list
//        verify(list).add(importedEvent);
//
//        // Verify IOException handling
//            try {
//                doThrow(IOException.class).when(objectMapper).readValue(chosenFile, Event.class);
//            } catch (IOException e) {
//                throw new RuntimeException(e);
//            }
//            adminCtrl.importEventLogic(bundle, fileChooser, list, objectMapper);
//        // Ensure the exception is caught and handled
//
//        // Verify JsonProcessingException handling
//            try {
//                doThrow(JsonProcessingException.class).when(objectMapper).readValue(chosenFile, Event.class);
//            } catch (IOException e) {
//                throw new RuntimeException(e);
//            }
//            adminCtrl.importEventLogic(bundle, fileChooser, list, objectMapper);
//        // Ensure the exception is caught and handled
//
//        // Verify no file chosen case
//        when(fileChooser.showOpenDialog(any())).thenReturn(null);
//        ObservableList<Event> list2 = mock(ObservableList.class);
//
//        adminCtrl.importEventLogic(bundle, fileChooser, list2, objectMapper);
//
//            // Verify that no event is added to the list when no file is chosen
//            verify(list2, never()).add(any(Event.class));
//        });
//
//    }
//
//    @Test
//    public void testDeleteEventsLogic() throws InterruptedException {
//        Platform.runLater(() -> {
//        // Mock the dependencies
//        TableView<Event> table = mock(TableView.class);
//        ObservableList<Event> list = FXCollections.observableArrayList();
//        Label deleteWarning = mock(Label.class);
//        Label deleteSuccessful = mock(Label.class);
//        TableView.TableViewSelectionModel<Event> selectionModel = mock(TableView.TableViewSelectionModel.class);
//
//
//        // Configure the behavior of the table view selection model to return an empty selection initially
//        when(table.getSelectionModel()).thenReturn(selectionModel);
//        when(selectionModel.getSelectedItems()).thenReturn(FXCollections.observableArrayList());
//        // Run the method when no events are selected
//        adminCtrl.deleteEventsLogic(table, list, deleteWarning, deleteSuccessful);
//        // Verify that deleteWarning label is made visible
//        verify(deleteWarning).setVisible(true);
//        verify(deleteSuccessful, never()).setVisible(true); // Make sure deleteSuccessful label is not made visible
//        // Reset the mocks for the next test
//        reset(deleteWarning, deleteSuccessful);
//
//        // Configure the behavior of the table view selection model to return a non-empty selection
//        when(selectionModel.getSelectedItems()).thenReturn(FXCollections.observableArrayList(new Event()));
//
//        // Run the method when events are selected and user confirms deletion
//        adminCtrl.deleteEventsLogic(table, list, deleteWarning, deleteSuccessful);
//
//
//        verify(deleteWarning, never()).setVisible(true); // Make sure deleteWarning label is not made visible
//
//        assertEquals(0, list.size());
//
//        });
//    }
//
//
//}
