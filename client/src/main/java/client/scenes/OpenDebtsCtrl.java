package client.scenes;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Event;
import commons.Participant;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ResourceBundle;

public class OpenDebtsCtrl implements Initializable {

    @Inject
    public OpenDebtsCtrl(ServerUtils server, MainCtrl mainCtrl) {
        this.server = server;
        this.mainCtrl = mainCtrl;
    }

    private final ServerUtils server;
    private final MainCtrl mainCtrl;

    private  List<Participant> participants; // Initialize the participants list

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
        scrollVbox.getChildren().clear();
        scrollVbox.requestLayout();
        mainCtrl.showEventScreen();
    }


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if( event!= null) {
            participants = event.getParticipants();
        }

        else {
            participants = new ArrayList<>();
        }
        server.registerForUpdate(p -> {
            Platform.runLater(() -> {
                boolean found = false;
                for (Participant participant : participants) {
                    if (participant.getId() == p.getId()) {
                        participants.remove(participant);
                        participants.add(p);
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    participants.add(p);
                }
                System.out.println("Participant added");
                refresh(); // Update the UI after receiving an update
            });
        }, mainCtrl.getEventCode());
    }
    @FXML
    public void refresh() {
        scrollVbox.getChildren().clear();
//        ResourceBundle resourceBundle = ResourceBundle.getBundle();
        event = server.getEvent(mainCtrl.getEventCode());
        if (event != null && event.getParticipants() != null) {
            participants = event.getParticipants();
            for (Participant p : participants) {
                p.getDebts().forEach((name, debt) -> {
                    if (debt > 0) {
                        if (!name.equals(p.getName())) {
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
                            controller.setServer(server);
                            controller.setMainCtrl(mainCtrl);
                            controller.refresh();
                            scrollVbox.getChildren().add(customElementRoot);
                        }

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


    public void stop() {
        server.stopUpdates();
    }


}
