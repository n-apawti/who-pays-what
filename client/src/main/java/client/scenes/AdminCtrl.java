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
        list.clear();
        list.addAll(server.getEvents());
        name.setCellValueFactory(new PropertyValueFactory<Event, String>("eventName"));
        date.setCellValueFactory(new PropertyValueFactory<Event, LocalDate>("creationDate"));
        activity.setCellValueFactory(new PropertyValueFactory<Event, LocalDateTime>("lastActivity"));
        activity.setComparator(Comparator.nullsLast(Comparator.reverseOrder()));
        table.setItems(list);
        table.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
    }
    public void updateLanguage(ResourceBundle rb) {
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
        TableSelectionModel<Event> row = table.getSelectionModel(); // the selected event to export
        if(row.getSelectedItem() == null){
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Selected Nothing");
            alert.setContentText("you forgot to select an Event, please select an event first before exporting");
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
                System.out.println("Choose a valid JSON file");
            } catch (IOException e) {
                System.out.println("File cannot be read. It might be corrupted or need administrator permission");
            }
        }

    }

    /**
     * a method that is connected to the button, when you press the button it will import an event
     */
    @FXML
    public void importEvent(){
        File file = fileChooser.showOpenDialog(new Stage());

        try{
            if(file == null) {
                System.out.println("File not chosen");
                return;
            }
            Event event = objectMapper.readValue(file, Event.class);
            server.addEvent(event);
            list.add(event);
        } catch (FileNotFoundException e){
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            System.out.println("Choose a valid JSON file");
        } catch (IOException e) {
            System.out.println("File cannot be read. It might be corrupted or need administrator permission");
        }
    }

    /**
     * a method that is connected to the button, when you press the button it will delete the selected events
     */
    @FXML
    public  void  deleteEvents()  {
        TableSelectionModel<Event> row = table.getSelectionModel(); // the selected event to export
        if(row.getSelectedItems().isEmpty()){
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Selected Nothing");
            alert.setContentText("you forgot to select an Event, please select at least one event before deleting it");
            alert.showAndWait();
        }else{
            List<Event> events = new ArrayList<>(row.getSelectedItems());
            list.removeAll(events); // Remove all selected events from the observable list
            for(Event event: events){
                server.removeEvent(event.getInviteCode());
            }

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
