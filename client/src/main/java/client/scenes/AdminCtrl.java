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
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableSelectionModel;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.*;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Scanner;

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

    ObservableList<Event> list2 = FXCollections.observableArrayList(
            new Event("test1"),
            new Event("Nathaniel"),
            new Event("oopp")
    );

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        server.addevent();
        server.addevent();
        list.addAll(server.getAllEvents());
        name.setCellValueFactory(new PropertyValueFactory<Event, String>("eventName"));
        date.setCellValueFactory(new PropertyValueFactory<Event, LocalDate>("creationDate"));
        activity.setCellValueFactory(new PropertyValueFactory<Event, LocalDateTime>("lastActivity"));
        activity.setComparator(Comparator.nullsLast(Comparator.reverseOrder()));
        table.setItems(list);
    }



    @FXML
    public void ExportEvent(){
        TableSelectionModel<Event> row = table.getSelectionModel();
        File file = fileChooser.showOpenDialog(new Stage());
        try{
            Event test =server.addevent();
            List<Event> events =  server.getAllEvents();
            Event event = row.getSelectedItem();
            String jsonText = objectMapper.writeValueAsString(event);
            //FileWriter fileWriter = new FileWriter(file);
            PrintWriter writer = new PrintWriter( file, "UTF-8");
           // fileWriter.write(jsonText);
            writer.print(jsonText);
            writer.close();

            server.removeEvent(test);

        } catch (FileNotFoundException e){
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    public void importEvent(){
        File file = fileChooser.showOpenDialog(new Stage());

        try{
            Scanner scanner = new Scanner(file);
//            String jsonString = "";
//            while (scanner.hasNextLine()){
//                jsonString+=scanner.nextLine();
//            }

            Event event = objectMapper.readValue(file, Event.class);
            server.addevent(event);
            list.add(event);


        } catch (FileNotFoundException e){
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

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
