package client.scenes;

import client.MyFXML;
import client.MyModule;
import client.utils.ServerUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Injector;
import commons.Event;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.core.GenericType;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.glassfish.jersey.client.ClientConfig;
import jakarta.ws.rs.client.Entity;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import static com.google.inject.Guice.createInjector;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

public class AdminCtrl {

    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);
    FileChooser fileChooser = new FileChooser();

    @Inject
    private ServerUtils server;
    private  MainCtrl mainCtrl;
    private ObjectMapper objectMapper = new ObjectMapper();

    @FXML
    private Button backButton;


    @FXML
    public void getText(){
        File file = fileChooser.showOpenDialog(new Stage());
        try{
            Event test =addevent();
            List<Event> events =  getAllEvents();
            String jsonText = objectMapper.writeValueAsString(events);
            //FileWriter fileWriter = new FileWriter(file);
            PrintWriter writer = new PrintWriter( file, "UTF-8");
           // fileWriter.write(jsonText);
            writer.print(jsonText);
            writer.close();

            removeEvent(test);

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
    private static final String SERVER = "http://localhost:8080/";

    public List<Event> getAllEvents(){
        return ClientBuilder.newClient(new ClientConfig()) //
                .target(SERVER).path("api/events") //
                .request(APPLICATION_JSON) //
                .accept(APPLICATION_JSON) //
                .get(new GenericType<List<Event>>() {});
    }

    public Event addevent() {
        Event event = new Event("test1");
        return ClientBuilder.newClient(new ClientConfig()) //
                .target(SERVER).path("api/events") //
                .request(APPLICATION_JSON) //
                .accept(APPLICATION_JSON) //
                .post(Entity.entity(event, APPLICATION_JSON), Event.class);
    }

    public Event removeEvent(Event event) {
        return ClientBuilder.newClient(new ClientConfig())
                .target(SERVER).path("api/events/"+event.getInviteCode())
                .request(APPLICATION_JSON)
                .accept(APPLICATION_JSON)
                .delete(new GenericType<Event>() {});

//        return ClientBuilder.newClient(new ClientConfig()) //
//                .target(SERVER).path("api/events.")+event.getInviteCode() //
//                .request(APPLICATION_JSON) //
//                .accept(APPLICATION_JSON) //
//                .delete(Entity.entity(event, APPLICATION_JSON), Event.class);
    }





}
