package client.scenes;

import client.MyFXML;
import client.MyModule;
import com.google.inject.Injector;
import commons.Event;

import commons.Participant;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Callback;

import javafx.scene.control.ScrollPane;

import java.io.IOException;

import static com.google.inject.Guice.createInjector;

public class OpenDebtsCtrl implements EventSetter {
    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);

    private Event event;
    private String eventCode;
    private String eventName;
    @FXML
    public VBox scrollVbox;

    @FXML
    private Button backButton;

    @FXML
    private ScrollPane debtScrollPane;

    @FXML
    private AnchorPane scrollAnchorPane;


    @FXML
    void handleBackToEventPageDebts() {
        // Close the current window and return to the StartScreen
        Stage stage = (Stage) backButton.getScene().getWindow();
        try {
            // Load the StartScreen page FXML file
            var screenRoot = FXML.load(EventCtrl.class, "client", "scenes", "Event.fxml");

            EventCtrl eventPageController = (EventCtrl) screenRoot.getKey();

            // Pass information about the selected event to the Event page controller
            eventPageController.setEventName(eventName);
            eventPageController.setEvent(event);
            eventPageController.setEventCode(eventCode);
            eventPageController.initializee();

            // Create a new scene with the loaded root node
            var screenScene = new Scene(screenRoot.getValue());
            screenScene.getStylesheets().add(EventCtrl.class.getResource("AppStyleSheet.css").toExternalForm());

            // Set the new scene to the stage
            stage.setScene(screenScene);

            // Optionally, set the title of the stage
            stage.setTitle(eventName);

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @FXML
    public void initializee() throws IOException {

        // Turn this on to see how it will look, without having to create a bunch of debts
        boolean prototype = true;


        if (event != null && event.getParticipants() != null) {
            if (prototype) {
                for (int i = 0; i < 10; i++) {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/scenes/DebtElement.fxml"));
                    Parent customElementRoot = loader.load();

                    DebtElementCtrl controller = loader.getController();
                    controller.setParticipant1(new Participant("name", "zev@gmail.com", "IBAN2930302", "KB39393"));
                    controller.setParticipant2(new Participant("name2", "zev@gmail.com2", "2IBAN2930302", "2KB39393"));
                    controller.setEvent(event);
                    controller.setEventCode(eventCode);
                    controller.setEventName(eventName);
                    controller.setUp();
                    scrollVbox.getChildren().add(customElementRoot);
                }
            } else {
                for (Participant p : event.getParticipants()) {
                    p.getDebts().forEach((name, debt) -> {
                        if (debt > 0) {
                            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/scenes/DebtElement.fxml"));
                            Parent customElementRoot;
                            try {
                                customElementRoot = loader.load();
                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }

                            DebtElementCtrl controller = loader.getController();
                            controller.setParticipant1(p);
                            controller
                                    .setParticipant2(
                                            event.getParticipants().stream()
                                                    .filter(x -> x.getName().equals(name))
                                                    .toList()
                                                    .getFirst());

                            scrollVbox.getChildren().add(customElementRoot);
                        }
                    });
                }
            }
//            for (Participant p : event.getParticipants()) {
//                // Load the FXML file
//                FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/scenes/DebtElement.fxml"));
//                Parent customElementRoot = loader.load();
//
//// Get the controller if you need to interact with it
//                DebtElementCtrl controller = loader.getController();
//
//// Add the custom element to the VBox
//                scrollVbox.getChildren().add(customElementRoot);
//                p.getDebts().forEach((name, debt) -> {
//                    scrollVbox.getChildren().addAll(new Button("Cut"), new Button("Copy"), new Button("Paste"));
//                });
//            }

        }


    }

    @FXML
    public void start() {

    }

    public ScrollPane getDebtScrollPane() {
        return debtScrollPane;
    }

    public void setDebtScrollPane(ScrollPane debtScrollPane) {
        this.debtScrollPane = debtScrollPane;
    }

    public Event getEvent() {
        return event;
    }

    @Override
    public void setEvent(Event event) {
        this.event = event;
    }

    @Override
    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
    }

    @Override
    public void setEventName(String eventName) {
        this.eventName = eventName;
    }


    public String getEventCode() {
        return eventCode;
    }

    public String getEventName() {
        return eventName;
    }

    public VBox getScrollVbox() {
        return scrollVbox;
    }

    public void setScrollVbox(VBox scrollVbox) {
        this.scrollVbox = scrollVbox;
    }

    public Button getBackButton() {
        return backButton;
    }

    public void setBackButton(Button backButton) {
        this.backButton = backButton;
    }

    public AnchorPane getScrollAnchorPane() {
        return scrollAnchorPane;
    }

    public void setScrollAnchorPane(AnchorPane scrollAnchorPane) {
        this.scrollAnchorPane = scrollAnchorPane;
    }
}
