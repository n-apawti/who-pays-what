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
import javafx.scene.text.Text;

import java.io.IOException;
import java.net.URL;
import java.util.*;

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
    private Text pageTitle;

    private ResourceBundle bundle = ResourceBundle.getBundle("bundles.language");


    @FXML
    void handleBackToEventPageDebts() {
        scrollVbox.getChildren().clear();
        scrollVbox.requestLayout();
        mainCtrl.showEventScreen();
    }


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        server.registerForUpdate(str -> {
            Platform.runLater(() -> {
                if(event!= null && str.equals(event.getInviteCode())){
                    System.out.println("Participant added");
                    refresh(); // Update the UI after receiving an update
                }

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
                p.getDebts().forEach((id, debt) -> {
                    if (debt > 0) {
                        if (!(id == p.getId())) {
                            FXMLLoader loader = new FXMLLoader(getClass().getResource("/client/scenes/DebtElement.fxml"));
                            Parent customElementRoot;
                            try {
                                customElementRoot = loader.load();
                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }

                            DebtElementCtrl controller = loader.getController();
                            controller.setParticipant1(p);
                            try {
                                controller
                                    .setParticipant2(
                                            event.getParticipants().stream()
                                                    .filter(x -> x.getId() == id)
                                                    .toList()
                                                    .getFirst());}
                            catch (NoSuchElementException e) {
                                controller.setParticipant2(null);
                            }

                            controller.setServer(server);
                            controller.setMainCtrl(mainCtrl);
                            controller.refresh(bundle);
                            scrollVbox.getChildren().add(customElementRoot);
                        }

                    }
                });
            }
        }
    }

    public void updateLanguage(ResourceBundle rb){
        bundle = rb;
        backButton.setText(bundle.getString("backButton"));
        pageTitle.setText(bundle.getString("openDebts"));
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
