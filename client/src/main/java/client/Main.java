/*
 * Copyright 2021 Delft University of Technology
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package client;

import client.scenes.*;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import com.google.inject.Injector;
import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.ResourceBundle;

import static com.google.inject.Guice.createInjector;

public class Main extends Application {

    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);
    private static ResourceBundle bundle;
    @Inject
    ServerUtils server;



    /**
     * Main method
     * @param args
     * @throws URISyntaxException
     * @throws IOException
     */
    public static void main(String[] args) throws URISyntaxException, IOException {
//        Configuration configuration = INJECTOR.getInstance(Configuration.class);
//        bundle = ResourceBundle.getBundle("bundle");
        launch();
    }

    /**
     * Method to start the application
     *
     * @param primaryStage
     * @throws IOException
     */
    @Override
    public void start(Stage primaryStage) throws IOException {

//        var overview = FXML.load(QuoteOverviewCtrl.class, "client", "scenes", "QuoteOverview.fxml");
//        var add = FXML.load(AddQuoteCtrl.class, "client", "scenes", "AddQuote.fxml");

        // Load your FXML file using FXML.load method

        var overview = FXML.load(StartScreenCtrl.class, "client", "scenes", "StartScreen.fxml");
        var eventPageRoot = FXML.load(EventCtrl.class, "client", "scenes", "Event.fxml");
        var addExpense = FXML.load(ExpenseCtrl.class, "client", "scenes", "AddExpense.fxml");
        var editExpense = FXML.load(ExpenseCtrl.class, "client", "scenes", "EditExpense.fxml");
        var openDebts = FXML.load(OpenDebtsCtrl.class, "client", "scenes", "OpenDebts.fxml");
        var contactDetails = FXML.load(ContactDetailsCtrl .class, "client", "scenes", "ContactDetails.fxml");
        var admin = FXML.load(AdminCtrl.class, "client", "scenes", "Admin.fxml");
        var adminPassword = FXML.load(AdminPasswordCtrl.class, "client", "scenes", "AdminPasswordPage.fxml");
        var invite = FXML.load(InviteCtrl.class, "client", "scenes", "Invite.fxml");
        var userSettings = FXML.load(UserSettingsCtrl.class, "client", "scenes", "UserSettings.fxml");
        var statistics = FXML.load(PieChartCtrl.class, "client", "scenes", "Statistics.fxml");
        var mainCtrl = INJECTOR.getInstance(MainCtrl.class);
        ResourceBundle bundle = ResourceBundle.getBundle("bundles.language", Locale.of(FXML.getLanguage()));



        mainCtrl.initialize(primaryStage, overview, eventPageRoot, addExpense, editExpense, openDebts, contactDetails, admin, adminPassword, invite, userSettings, statistics);
        mainCtrl.updateLanguage(bundle);
        primaryStage.setOnCloseRequest(e -> {
                openDebts.getKey().stop();

        });

//        var scene = new Scene(overview.getValue());
//        scene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());
//        primaryStage.setScene(scene);
//        primaryStage.setTitle("My Event App");
//        primaryStage.show();
    }
}