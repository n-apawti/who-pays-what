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
package client.scenes;

import commons.Event;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;
import javafx.util.Pair;
import org.simplejavamail.api.email.Email;
import org.simplejavamail.api.mailer.Mailer;
import org.simplejavamail.api.mailer.config.TransportStrategy;
import org.simplejavamail.email.EmailBuilder;
import org.simplejavamail.mailer.MailInvalidAddressException;
import org.simplejavamail.mailer.MailerBuilder;

import java.io.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

public class MainCtrl {
    @FXML
    private ResourceBundle resources;
    private Stage primaryStage;
    private String styleSheet = "AppStyleSheet.css";
    private StartScreenCtrl startScreenCtrl;
    EventCtrl eventCtrl;
    ExpenseCtrl addExpenseCtrl;
    ExpenseCtrl editExpenseCtrl;
    OpenDebtsCtrl openDebtsCtrl;
    UserSettingsCtrl userSettingsCtrl;
    AdminCtrl adminCtrl;
    AdminPasswordCtrl adminPasswordCtrl;
    ContactDetailsCtrl contactDetailsCtrl;
    DebtElementCtrl debtElementCtrl;
    InviteCtrl inviteCtrl;
    PieChartCtrl pieChartCtrl;

    private Scene startScreen;
    private Scene eventScreen;
    private Scene openDebtsScreen;
    private Scene debtElementScreen;
    private Scene addExpenseScreen;
    private Scene editExpenseScreen;
    private Scene userSettingsScreen;
    private Scene adminScreen;
    private Scene adminPasswordScreen;
    private Scene contactDetailsScreen;
    private Scene inviteScreen;
    List<Scene> allScenes = new ArrayList<>();
    protected boolean isValidEmailCredentials;
    private Scene pieChartScreen;

    public String getEventCode() {
        return eventCode;
    }

    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
    }

    private String eventCode;

    public void showStartScreen() {
        primaryStage.setTitle("StartScreen");
        primaryStage.setScene(startScreen);
        startScreenCtrl.refresh();
        primaryStage.show();
    }

    public void showInviteScreen() {
        inviteCtrl.refresh();
        primaryStage.setTitle("Invite");
        primaryStage.setScene(inviteScreen);
        primaryStage.show();
    }

    public void showEventScreen() {
        primaryStage.setTitle("Events");
        primaryStage.setScene(eventScreen);
        eventCtrl.refresh();
        primaryStage.show();
    }

    public void showContactDetailsScreen() {
        contactDetailsCtrl.refresh();
        primaryStage.setTitle("Contact details");
        primaryStage.setScene(contactDetailsScreen);
        primaryStage.show();
    }

    public void showAddExpenseScreen() {
        primaryStage.setTitle("Add expense");
        primaryStage.setScene(addExpenseScreen);
        addExpenseCtrl.refresh();
        primaryStage.show();
    }

    public void showEditExpenseScreen() {
        primaryStage.setTitle("Edit expense");
        primaryStage.setScene(editExpenseScreen);
        primaryStage.show();
    }

    public void showOpenDebtsScreen() {
        primaryStage.setTitle("Open debts");
        primaryStage.setScene(openDebtsScreen);
        openDebtsCtrl.refresh();
        primaryStage.show();
    }

    public void showAdminScreen() {
        primaryStage.setTitle("Admin");
        primaryStage.setScene(adminScreen);
        adminCtrl.refresh();
        primaryStage.show();
    }

    public void showAdminPasswordScreen() {
        primaryStage.setTitle("Admin");
        primaryStage.setScene(adminPasswordScreen);
        adminPasswordCtrl.refresh();
        primaryStage.show();
    }

    public void showSettingsScreen() {
        primaryStage.setTitle("Settings");
        primaryStage.setScene(userSettingsScreen);
        userSettingsCtrl.refresh();
        primaryStage.show();
    }


    public void showPieChartScreen() {
        primaryStage.setTitle("Statistics");
        primaryStage.setScene(pieChartScreen);
        pieChartCtrl.refresh();
        primaryStage.show();
    }

    public ContactDetailsCtrl getContactDetailsCtrl() {
        return contactDetailsCtrl;
    }


    public ExpenseCtrl getAddExpenseCtrl() {
        return addExpenseCtrl;
    }

    public ExpenseCtrl getEditExpenseCtrl() {
        return editExpenseCtrl;
    }

    public void setContactDetailsCtrl(ContactDetailsCtrl contactDetailsCtrl) {
        this.contactDetailsCtrl = contactDetailsCtrl;
    }

    public List<Scene> getAllScenes() {
        return allScenes;
    }

    public void initialize(Stage primaryStage,
                           Pair<StartScreenCtrl, Parent> startPair,
                           Pair<EventCtrl, Parent> eventPair,
                           Pair<ExpenseCtrl, Parent> addExpensePair,
                           Pair<ExpenseCtrl, Parent> editExpensePair,
                           Pair<OpenDebtsCtrl, Parent> openDebtsPair,
                           Pair<ContactDetailsCtrl, Parent> contactPair,
                           Pair<AdminCtrl, Parent> adminPair,
                           Pair<AdminPasswordCtrl, Parent> adminPasswordPair,
                           Pair<InviteCtrl, Parent> invitePair,
                           Pair<UserSettingsCtrl, Parent> userSettingsPair,
                           Pair<PieChartCtrl, Parent> pieChartPair

    ) {
        this.primaryStage = primaryStage;

        startScreenCtrl = startPair.getKey();
        startScreen = new Scene(startPair.getValue());

        eventCtrl = eventPair.getKey();
        eventScreen = new Scene(eventPair.getValue());

        addExpenseCtrl = addExpensePair.getKey();
        addExpenseScreen = new Scene(addExpensePair.getValue());

        editExpenseCtrl = editExpensePair.getKey();
        editExpenseScreen = new Scene(editExpensePair.getValue());

        openDebtsCtrl = openDebtsPair.getKey();
        openDebtsScreen = new Scene(openDebtsPair.getValue());

        contactDetailsCtrl = contactPair.getKey();
        contactDetailsScreen = new Scene(contactPair.getValue());

        adminCtrl = adminPair.getKey();
        adminScreen = new Scene(adminPair.getValue());

        adminPasswordCtrl = adminPasswordPair.getKey();
        adminPasswordScreen = new Scene(adminPasswordPair.getValue());

        inviteCtrl = invitePair.getKey();
        inviteScreen = new Scene(invitePair.getValue());

        userSettingsCtrl = userSettingsPair.getKey();
        userSettingsScreen = new Scene(userSettingsPair.getValue());

        pieChartCtrl = pieChartPair.getKey();
        pieChartScreen = new Scene(pieChartPair.getValue());

        allScenes.add(startScreen);
        allScenes.add(eventScreen);
        allScenes.add(openDebtsScreen);
        allScenes.add(addExpenseScreen);
        allScenes.add(editExpenseScreen);
        allScenes.add(userSettingsScreen);
        allScenes.add(adminScreen);
        allScenes.add(adminPasswordScreen);
        allScenes.add(contactDetailsScreen);
        allScenes.add(inviteScreen);
        allScenes.add(pieChartScreen);

        styleSheet = readConfigValue("ColorScheme");
        String url = StartScreenCtrl.class.getResource(styleSheet).toExternalForm();
        allScenes.forEach(x -> x.getStylesheets().add(url));
        addShortcuts();

        isValidEmailCredentials = testEmailCredentials();

        showOverview();
        primaryStage.show();
    }

    public void addShortcuts() {
        // overview Shortcuts, the texfield related are in the refresh methode since its private
        startScreen.getAccelerators().put(
                KeyCombination.keyCombination("esc"),
                this::showSettingsScreen
        );
        startScreen.getAccelerators().put(
                KeyCombination.keyCombination("ctrl+a"),
                this::showAdminScreen
        );

// event Shortcuts
        eventScreen.getAccelerators().put(
                KeyCombination.keyCombination("esc"),
                this::showOverview
        );
        eventScreen.getAccelerators().put(
                KeyCombination.keyCombination("ctrl+d"),
                this::showOpenDebtsScreen
        );
        eventScreen.getAccelerators().put(
                KeyCombination.keyCombination("ctrl+i"),
                this::showInviteScreen
        );
        eventScreen.getAccelerators().put(
                KeyCombination.keyCombination("ctrl+s"),
                this::showPieChartScreen
        );
        eventScreen.getAccelerators().put(
                KeyCombination.keyCombination("ctrl+p"),
                () -> eventCtrl.handleAddParticipant()
        );

        eventScreen.getAccelerators().put(
                KeyCombination.keyCombination("ctrl+e"),
                () -> eventCtrl.handleAddExpense()
        );
        // expense shortcuts
        addExpenseScreen.getAccelerators().put(
                KeyCombination.keyCombination("ctrl+o"),
                () -> addExpenseCtrl.handleAddExpenseButton(null)
        );

        addExpenseScreen.getAccelerators().put(
                KeyCombination.keyCombination("esc"),
                () -> addExpenseCtrl.handleBackToEventPageExpense()
        );
        //contact details
        contactDetailsScreen.getAccelerators().put(
                KeyCombination.keyCombination("esc"),
                () -> contactDetailsCtrl.handleAbortButton()
        );

        contactDetailsScreen.getAccelerators().put(
                KeyCombination.keyCombination("ctrl+o"),
                () -> contactDetailsCtrl.handleOkButton()
        );
// opendebts shortcut
        openDebtsScreen.getAccelerators().put(
                KeyCombination.keyCombination("esc"),
                () -> openDebtsCtrl.handleBackToEventPageDebts()
        );
        // piechart shortcut
        pieChartScreen.getAccelerators().put(
                KeyCombination.keyCombination("esc"),
                () -> pieChartCtrl.handleBackToEventPage()
        );


    }

    public void setAllScenes(List<Scene> allScenes) {
        this.allScenes = allScenes;
    }

    public static String readConfigValue(String key) {
        String value = null;
        try (BufferedReader br = new BufferedReader(new FileReader("client/config.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith(key + "=")) {
                    value = line.substring(key.length() + 1);
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Couldn't find the attribute. Check for typo");
        }
        return value;
    }

    /**
     * Method to show the overview
     */
    public void showOverview() {
        startScreen.getStylesheets().add(StartScreenCtrl.class.getResource(styleSheet).toExternalForm());
        primaryStage.setTitle("Start screen");
        primaryStage.setScene(startScreen);
//      startScreenCtrl.refresh();
    }
    public static void writeConfigEvents(Event event){
        String eventCode;
        String temp = event.getInviteCode();
        for(int i = 1; i<7; i++) {
            eventCode = readConfigValue("EventCode" + i);
            if(eventCode == null || temp.equals(eventCode)){
                writeToConfig("EventCode" + i, temp);
                break;
            }
            writeToConfig("EventCode" + i, temp);
            temp = eventCode;
        }

    }

    public static Date convertToDate(LocalDate localDate)  {
        Instant instant = localDate.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant();
        return Date.from(instant);
    }

    public static LocalDate convertToLocalDate(Date date) {
        Instant instant = date.toInstant();
        return instant.atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static void writeToConfig(String attribute, String newValue) {
        try {
            File file = new File("client/config.txt");
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            StringBuilder content = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                // Check if the line corresponds to any attribute that needs to be updated
                boolean updated = false;
                if (line.startsWith(attribute + "=")) {
                    // Change the value of the attribute
                    line = attribute + "=" + newValue;
                }
                content.append(line).append("\n");
            }
            reader.close();

            // Write the modified contents back to the file
            BufferedWriter writer = new BufferedWriter(new FileWriter(file));
            writer.write(content.toString());
            writer.close();

            System.out.println("Config file updated successfully.");
        } catch (IOException e) {
            System.err.println("Error occurred while updating config file: " + e.getMessage());
        }
    }

//    /**
//     * Method to show the add
//     */
//    public void showAdd() {
//        primaryStage.setTitle("Quotes: Adding Quote");
//        primaryStage.setScene(add);
//        add.setOnKeyPressed(e -> addCtrl.keyPressed(e));
//    }

        public void updateLanguage (ResourceBundle resourceBundle){
            resources = resourceBundle;
            ContactDetailsCtrl contactDetailsCtrl = getContactDetailsCtrl();
            contactDetailsCtrl.updateLanguage(resources);

            ExpenseCtrl expenseCtrl = getAddExpenseCtrl();
            expenseCtrl.updateLanguage(resources);

            AdminCtrl adminCtrl = getAdminCtrl();
            adminCtrl.updateLanguage(resources);

            StartScreenCtrl startScreenCtrl = getStartScreenCtrl();
            startScreenCtrl.updateLanguage(resources);

            AdminPasswordCtrl adminPasswordCtrl = getAdminPasswordCtrl();
            adminPasswordCtrl.updateLanguage(resources);

            OpenDebtsCtrl openDebtsCtrl = getOpenDebtsCtrl();
            openDebtsCtrl.updateLanguage(resources);

            InviteCtrl inviteCtrl = getInviteCtrl();
            inviteCtrl.updateLanguage(resources);

            EventCtrl eventCtrl = getEventCtrl();
            eventCtrl.updateLanguage(resources);

            UserSettingsCtrl userSettingsCtrl = getUserSettingsCtrl();
            userSettingsCtrl.updateLanguage(resources);
        }

        private static boolean testEmailCredentials () {
            Email email = EmailBuilder.startingBlank()
                    .from("OOPP-Team-60", "ooppteam60@gmail.com")
                    .to("", "exemplary@gmail.com")
                    .withSubject("")
                    .withPlainText("")
                    .buildEmail();

            String host = readConfigValue("Host");
            String portString = readConfigValue("Port");
            int port;
            try {
                port = Integer.parseInt(portString);
            } catch (NumberFormatException e) {
                System.out.println("Invalid port number. Please enter a valid port.");
                return false;
            }
            String username = readConfigValue("FromEmail");
            String password = readConfigValue("EmailPassword");

            Mailer mailer = MailerBuilder
                    .withSMTPServer(host, port, username, password)
                    .withTransportStrategy(TransportStrategy.SMTP_TLS)
                    .buildMailer();

            // Send the email
            try {
                mailer.sendMail(email);
                return true;
            } catch (MailInvalidAddressException e) {
                return false;
            }
        }

        private UserSettingsCtrl getUserSettingsCtrl () {
            return userSettingsCtrl;
        }

        private EventCtrl getEventCtrl () {
            return eventCtrl;
        }

        private InviteCtrl getInviteCtrl () {
            return inviteCtrl;
        }

        private OpenDebtsCtrl getOpenDebtsCtrl () {
            return openDebtsCtrl;
        }

        private AdminPasswordCtrl getAdminPasswordCtrl () {
            return adminPasswordCtrl;
        }

        private StartScreenCtrl getStartScreenCtrl () {
            return startScreenCtrl;
        }

        private AdminCtrl getAdminCtrl () {
            return adminCtrl;
        }

        public void changeStyleSheet (String styleSheet){
            allScenes.forEach(x -> x.getStylesheets().clear());
            allScenes.forEach(x -> x.getStylesheets().add(styleSheet));
        }
    }