package client.scenes;

import client.MyFXML;
import client.MyModule;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import com.google.inject.Injector;
import commons.Event;

import commons.Participant;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import javafx.scene.control.ScrollPane;

import java.io.IOException;
import java.util.ResourceBundle;

import static com.google.inject.Guice.createInjector;

public class OpenDebtsCtrl {

    @Inject
    public OpenDebtsCtrl(ServerUtils server, MainCtrl mainCtrl) {
        this.server = server;
        this.mainCtrl = mainCtrl;
    }

    private final ServerUtils server;
    private final MainCtrl mainCtrl;

    @FXML
    private ResourceBundle resources;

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
        mainCtrl.showEventScreen();
//        Stage stage = (Stage) backButton.getScene().getWindow();
//        try {
//            var screenRoot = FXML.load(EventCtrl.class, "client", "scenes", "Event.fxml");
//
//            EventCtrl eventPageController = (EventCtrl) screenRoot.getKey();
//
//            eventPageController.setEventName(eventName);
//            eventPageController.setEvent(event);
//            eventPageController.setEventCode(eventCode);
//            eventPageController.initializee();
//
//            var screenScene = new Scene(screenRoot.getValue());
//            screenScene.getStylesheets().add(EventCtrl.class.getResource("AppStyleSheet.css").toExternalForm());
//
//            stage.setScene(screenScene);
//
//            stage.setTitle(eventName);
//
//            // Show the stage
//            stage.show();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
    }


    @FXML
    public void initializee() throws IOException {
//        ResourceBundle resourceBundle = ResourceBundle.getBundle();
        event = server.getEvent(mainCtrl.getEventCode());
        if (event != null && event.getParticipants() != null) {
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
                        controller.setUp();
                        scrollVbox.getChildren().add(customElementRoot);
                    }
                });
            }
        }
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
