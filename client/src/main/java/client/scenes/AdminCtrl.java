package client.scenes;

import client.MyFXML;
import client.MyModule;
import client.utils.ServerUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.google.inject.Inject;
import com.google.inject.Injector;
import commons.Event;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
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

import static com.google.inject.Guice.createInjector;

public class AdminCtrl implements Initializable {

    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);
    FileChooser fileChooser = new FileChooser();

    @Inject
    private ServerUtils server;

    private ObjectMapper objectMapper = JsonMapper.builder()
            .findAndAddModules()
            .build();

    @FXML
    private Button backButton;

    @FXML
    TableView<Event> table;

    @FXML
    private TableColumn<Event, String> name;
    @FXML
    private TableColumn<Event, LocalDate> date;
    @FXML
    private TableColumn<Event, LocalDateTime> activity;

    private ObservableList<Event> list = FXCollections.observableArrayList();

    /**
     * Method to initialize the controller
     * @param location the location
     * @param resources the resources
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {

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
                throw new RuntimeException(e);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

    }

    /**
     * a method that is connected to the button, when you press the buton it will import an event
     */
    @FXML
    public void importEvent(){
        File file = fileChooser.showOpenDialog(new Stage());

        try{
            Event event = objectMapper.readValue(file, Event.class);
            server.addEvent(event);
            list.add(event);
        } catch (FileNotFoundException e){
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * a method that is connected to the button, when you press the buton it will delete the selected events
     */
    @FXML
    public  void  deleteEvents()  {
        TableSelectionModel<Event> row = table.getSelectionModel(); // the selected event to export
        if(row.getSelectedItems().isEmpty()){
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Selected Nothing");
            alert.setContentText("you forgot to select an Event, please select atleast one event before deleting it");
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
        // Close the current window and return to the StartScreen
        Stage stage = (Stage) backButton.getScene().getWindow();

        try {
            // Load the StartScreen page FXML file
            var startScreenRoot = FXML.load(StartScreenCtrl.class, "client", "scenes", "StartScreen.fxml");

            // Create a new scene with the loaded root node
            var startScreenScene = new Scene(startScreenRoot.getValue());
            startScreenScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());

            // Set the new scene to the stage
            stage.setScene(startScreenScene);

            // Optionally, set the title of the stage
            stage.setTitle("Start Screen");

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
