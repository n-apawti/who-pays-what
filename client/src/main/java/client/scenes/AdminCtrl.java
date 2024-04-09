package client.scenes;

import client.utils.ServerUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.google.inject.Inject;
import commons.Event;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;


public class AdminCtrl implements Initializable {
    @FXML
    public Label deleteWarning;
    @FXML
    public Label deleteSuccessful;

    @Inject
    public AdminCtrl(ServerUtils server, MainCtrl mainCtrl) {
        this.server = server;
        this.mainCtrl = mainCtrl;
    }

    private final ServerUtils server;
    private final MainCtrl mainCtrl;
    FileChooser fileChooser = new FileChooser();


    private ObjectMapper objectMapper = JsonMapper.builder()
            .findAndAddModules()
            .build();

    @FXML
    private Button backButton;
    @FXML
    private Button export;
    @FXML
    private Button importEvent;
    @FXML
    private Button delete;

    @FXML
    TableView<Event> table;

    @FXML
    private TableColumn<Event, String> name;
    @FXML
    private TableColumn<Event, LocalDate> date;
    @FXML
    private TableColumn<Event, LocalDateTime> activity;

    private ObservableList<Event> list = FXCollections.observableArrayList();
    private ResourceBundle bundle = ResourceBundle.getBundle("bundles.language", Locale.getDefault());

    /**
     * Method to initialize the controller
     * @param location the location
     * @param resources the resources
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initializeLogic(list, name, date, activity, table, deleteWarning, deleteSuccessful);
    }

    public void initializeLogic(ObservableList<Event> list, TableColumn<Event, String> name, TableColumn<Event, LocalDate> date, TableColumn<Event, LocalDateTime> activity, TableView<Event> table, Label deleteWarning, Label deleteSuccessful) {
        list.clear();
        list.addAll(server.getEvents());
        name.setCellValueFactory(new PropertyValueFactory<Event, String>("eventName"));
        date.setCellValueFactory(new PropertyValueFactory<Event, LocalDate>("creationDate"));
        activity.setCellValueFactory(new PropertyValueFactory<Event, LocalDateTime>("lastActivity"));
        activity.setComparator(Comparator.nullsLast(Comparator.reverseOrder()));
        table.setItems(list);
        table.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        deleteWarning.setVisible(false);
        deleteSuccessful.setVisible(false);
        String lang = mainCtrl.readConfigValue("Language");
        if(!Objects.equals(lang, "English")){
            table.setPlaceholder(new Label(""));
        }
    }

    public void updateLanguage(ResourceBundle rb) {
        updateLanguageLogic(rb,name,date,activity,backButton,export,importEvent,delete);
    }

    public void updateLanguageLogic(ResourceBundle rb, TableColumn<Event, String> name, TableColumn<Event, LocalDate> date, TableColumn<Event, LocalDateTime> activity, Button backButton, Button export, Button importEvent, Button delete) {
        bundle = rb;
        name.setText(bundle.getString("eventNameLabel"));
        date.setText(bundle.getString("creationDateLabel"));
        activity.setText(bundle.getString("lastActivityLabel"));
        backButton.setText(bundle.getString("backButton"));
        export.setText(bundle.getString("exportButton"));
        importEvent.setText(bundle.getString("importButton"));
        delete.setText(bundle.getString("deleteButton"));
    }

    public void refresh(){
        refreshLogic(list,name,date,activity,table);
    }

    public void refreshLogic(ObservableList<Event> list, TableColumn<Event, String> name, TableColumn<Event, LocalDate> date, TableColumn<Event, LocalDateTime> activity, TableView<Event> table) {
        list.clear();
        list.addAll(server.getEvents());
        name.setCellValueFactory(new PropertyValueFactory<Event, String>("eventName"));
        date.setCellValueFactory(new PropertyValueFactory<Event, LocalDate>("creationDate"));
        activity.setCellValueFactory(new PropertyValueFactory<Event, LocalDateTime>("lastActivity"));
        activity.setComparator(Comparator.nullsLast(Comparator.reverseOrder()));
        table.setItems(list);
        table.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
    }

    /**
     * method to export the selected event
     */
    @FXML
    public void ExportEvent(){
        exportEventLogic(bundle, table, fileChooser, objectMapper, list);

    }

    void exportEventLogic(ResourceBundle bundle, TableView<Event> table, FileChooser fileChooser, ObjectMapper objectMapper, ObservableList<Event> list) {
        TableSelectionModel<Event> row = table.getSelectionModel(); // the selected event to export
        if(row.getSelectedItem() == null){
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(bundle.getString("noSelectionWarning"));
            alert.setContentText(bundle.getString("noSelectionMessage"));
            alert.showAndWait();
        }else{
            File file = fileChooser.showOpenDialog(new Stage());
            try{
                Event event = row.getSelectedItem();
                String jsonText = objectMapper.writeValueAsString(event); // get json string of the event
                PrintWriter writer = new PrintWriter( file, "UTF-8");
                writer.print(jsonText);
                writer.close();
            } catch (FileNotFoundException e){
                e.printStackTrace();
            } catch (JsonProcessingException e) {
                System.out.println(bundle.getString("validJSONWarning"));
            } catch (IOException e) {
                System.out.println(bundle.getString("corruptedJSONWarning"));
            }
        }
    }

    /**
     * a method that is connected to the button, when you press the button it will import an event
     */
    @FXML
    public void importEvent(){
        importEventLogic(bundle, fileChooser, list, objectMapper);
    }

    void importEventLogic(ResourceBundle bundle, FileChooser fileChooser, ObservableList<Event> list, ObjectMapper objectMapper) {
        File file = fileChooser.showOpenDialog(new Stage());

        try{
            if(file == null) {
                System.out.println(bundle.getString("noFileWarning"));
                return;
            }
            Event event = objectMapper.readValue(file, Event.class);
            server.addEvent(event);
            list.add(event);
        } catch (FileNotFoundException e){
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            System.out.println(bundle.getString("validJSONWarning"));
        } catch (IOException e) {
            System.out.println(bundle.getString("corruptedJSONWarning"));
        }
    }

    private Thread timerThread;
    /**
     * a method that is connected to the button, when you press the button it will delete the selected events
     */
    @FXML
    public  void  deleteEvents()  {
        deleteEventsLogic(table, list, deleteWarning, deleteSuccessful);
    }

    void deleteEventsLogic(TableView<Event> table, ObservableList<Event> list, Label deleteWarning, Label deleteSuccessful) {
        TableSelectionModel<Event> row = table.getSelectionModel(); // the selected event to export
        if(row.getSelectedItems().isEmpty()){
            if(timerThread != null) {
                try {
                    timerThread.join();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            deleteWarning.setVisible(true);
        }else{
            deleteWarning.setVisible(false);
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Confirmation Dialog");
                alert.setHeaderText("Are you sure you want to continue?");
                alert.setContentText("Click OK to continue, or Cancel to stop.");

                // Show the confirmation alert and wait for user input
                alert.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.OK) {
                        System.out.println("Deleting Events");
                        List<Event> events = new ArrayList<>(row.getSelectedItems());
                        list.removeAll(events); // Remove all selected events from the observable list
                        for (Event event : events) {
                            server.removeEvent(event.getInviteCode());
                        }
                        deleteSuccessful.setVisible(true);

                        timerThread = new Thread(() -> {
                            try {
                                Thread.sleep(3000); //Wait for 3 sec
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                            System.out.println("Timer ended.");
                            deleteSuccessful.setVisible(false);
                        });
                        timerThread.start();
                    } else {
                        System.out.println("Cancelled event deletion");
                    }
                });
        }
    }

    /**
     * action to go back to startScreen
     */
    @FXML
    private void handleBackToStartScreen() {
        mainCtrl.showStartScreen();
    }


}
