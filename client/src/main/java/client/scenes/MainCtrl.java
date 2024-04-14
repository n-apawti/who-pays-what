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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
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
    private EventCtrl eventCtrl;
    private ExpenseCtrl addExpenseCtrl;
    private ExpenseCtrl editExpenseCtrl;
    private OpenDebtsCtrl openDebtsCtrl;
    private UserSettingsCtrl userSettingsCtrl;
    private AdminCtrl adminCtrl;
    private AdminPasswordCtrl adminPasswordCtrl;
    private ContactDetailsCtrl contactDetailsCtrl;
    private DebtElementCtrl debtElementCtrl;
    private InviteCtrl inviteCtrl;
    private PieChartCtrl pieChartCtrl;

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
    private List<Scene> allScenes = new ArrayList<>();
    protected boolean isValidEmailCredentials;
    private Scene pieChartScreen;
    protected static final SimpleDateFormat DATEFORMAT = new SimpleDateFormat("dd/MM/yyyy");


    /**
     * Getter for the event code
     *
     * @return the event code
     */
    public String getEventCode() {
        return eventCode;
    }

    /**
     * Setter for the event code
     *
     * @param eventCode
     */
    public void setEventCode(String eventCode) {
        this.eventCode = eventCode;
    }

    private String eventCode;

    /**
     * Method to show the start screen
     */
    public void showStartScreen() {
        primaryStage.setTitle("StartScreen");
        primaryStage.setScene(startScreen);
        startScreenCtrl.refresh();
        primaryStage.show();
    }

    /**
     * Method to show the invite screen
     */
    public void showInviteScreen() {
        inviteCtrl.refresh();
        primaryStage.setTitle("Invite");
        primaryStage.setScene(inviteScreen);
        primaryStage.show();
    }

    /**
     * Method to show the event screen
     */
    public void showEventScreen() {
        primaryStage.setTitle("Events");
        primaryStage.setScene(eventScreen);
        eventCtrl.refresh();
        primaryStage.show();
    }

    /**
     * Method to show the contact details screen
     */
    public void showContactDetailsScreen() {
        contactDetailsCtrl.refresh();
        primaryStage.setTitle("Contact details");
        primaryStage.setScene(contactDetailsScreen);
        primaryStage.show();
    }

    /**
     * Method to show the add expense screen
     */
    public void showAddExpenseScreen() {
        primaryStage.setTitle("Add expense");
        primaryStage.setScene(addExpenseScreen);
        addExpenseCtrl.refresh();
        primaryStage.show();
    }

    /**
     * Method to show the edit expense screen
     */
    public void showEditExpenseScreen() {
        primaryStage.setTitle("Edit expense");
        primaryStage.setScene(editExpenseScreen);
        primaryStage.show();
    }

    /**
     * Method the show the opendebts screen
     */
    public void showOpenDebtsScreen() {
        primaryStage.setTitle("Open debts");
        primaryStage.setScene(openDebtsScreen);
        openDebtsCtrl.refresh();
        primaryStage.show();
    }

    /**
     * Method to show the admin screen
     */
    public void showAdminScreen() {
        primaryStage.setTitle("Admin");
        primaryStage.setScene(adminScreen);
        adminCtrl.refresh();
        primaryStage.show();
    }

    /**
     * Method to log in to the admin page
     */
    public void showAdminPasswordScreen() {
        primaryStage.setTitle("Admin");
        primaryStage.setScene(adminPasswordScreen);
        adminPasswordCtrl.refresh();
        primaryStage.show();
    }

    /**
     * Method to show the settings menu screen
     */
    public void showSettingsScreen() {
        primaryStage.setTitle("Settings");
        primaryStage.setScene(userSettingsScreen);
        userSettingsCtrl.refresh();
        primaryStage.show();
    }

    /**
     * Method to show the screen with pie chart
     */
    public void showPieChartScreen() {
        primaryStage.setTitle("Statistics");
        primaryStage.setScene(pieChartScreen);
        pieChartCtrl.refresh();
        primaryStage.show();
    }

    /**
     * Setter for the contact details controller class
     *
     * @param contactDetailsCtrl
     */
    public void setContactDetailsCtrl(ContactDetailsCtrl contactDetailsCtrl) {
        this.contactDetailsCtrl = contactDetailsCtrl;
    }

    /**
     * Getter to obtain all the scenes
     *
     * @return allScenes list
     */
    public List<Scene> getAllScenes() {
        return allScenes;
    }

    /**
     * Initialize method: initializes all the scenes with stylesheet
     *
     * @param primaryStage      the stage
     * @param startPair
     * @param eventPair
     * @param addExpensePair
     * @param editExpensePair
     * @param openDebtsPair
     * @param contactPair
     * @param adminPair
     * @param adminPasswordPair
     * @param invitePair
     * @param userSettingsPair
     * @param pieChartPair
     */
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

    /**
     * Method that adds shortcuts to different screens to increase usability
     */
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
        eventShortcuts();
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

    private void eventShortcuts() {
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
    }

    /**
     * Prepares all Scenes
     *
     * @param allScenes list of all scenes
     */
    public void setAllScenes(List<Scene> allScenes) {
        this.allScenes = allScenes;
    }

    /**
     * Filereader for config file
     *
     * @param key the parameter
     * @return the value
     */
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
        startScreen.getStylesheets().add(StartScreenCtrl.class.getResource(styleSheet)
                .toExternalForm());
        primaryStage.setTitle("Start screen");
        primaryStage.setScene(startScreen);
//      startScreenCtrl.refresh();
    }

    /**
     * Writer for config file preset event slots
     *
     * @param event an event in which you participate
     */
    public static void writeConfigEvents(Event event) {
        String newEventCode = event.getInviteCode();
        String eventCode;
        String temp = newEventCode;
        for (int i = 1; i < 7; i++) {
            eventCode = readConfigValue("EventCode" + i);
            if(eventCode == null || temp.equals(eventCode)){
                writeToConfig("EventCode" + i, temp);
                break;
            }
            writeToConfig("EventCode" + i, temp);
            if (newEventCode.equals(eventCode)) break;
            temp = eventCode;
        }

    }

    /**
     * Method to convert LocalDate to Date
     * @param localDate the date
     * @return the date as Date
     */
    public static Date convertToDate(LocalDate localDate)  {
        Instant instant = localDate.atStartOfDay().atZone(ZoneId.systemDefault()).toInstant();
        return Date.from(instant);
    }

    /**
     * Method to convert Date to LocalDate
     * @param date the date
     * @return the date as LocalDate
     */
    public static LocalDate convertToLocalDate(Date date) {
        Instant instant = date.toInstant();
        return instant.atZone(ZoneId.systemDefault()).toLocalDate();
    }

    /**
     * Writes key-value pairs to config
     *
     * @param attribute the parameter (key)
     * @param newValue  the value
     */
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

    /**
     * Update function, after you change the language
     *
     * @param resourceBundle
     */
    public void updateLanguage(ResourceBundle resourceBundle) {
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

        PieChartCtrl pieChartCtrl = getPieChartCtrl();
        pieChartCtrl.updateLanguage(resources);
    }

    private static boolean testEmailCredentials() {
        Email email = EmailBuilder.startingBlank()
                .from("OOPP-Team-60", "ooppteam60@gmail.com")
                .to("", "exemplaryRandomNon_Existent771@gmail.com")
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

    /**
     * Getter the controller class for contact details
     *
     * @return controller class
     */
    public ContactDetailsCtrl getContactDetailsCtrl() {
        return contactDetailsCtrl;
    }

    /**
     * Get the controller class for addexpense
     *
     * @return controller class
     */
    public ExpenseCtrl getAddExpenseCtrl() {
        return addExpenseCtrl;
    }

    /**
     * Get the edit expense controller class
     *
     * @return edit expense controller class
     */
    public ExpenseCtrl getEditExpenseCtrl() {
        return editExpenseCtrl;
    }

    private UserSettingsCtrl getUserSettingsCtrl() {
        return userSettingsCtrl;
    }

    /**
     * Getter for the controller of event page
     *
     * @return the controller
     */
    public EventCtrl getEventCtrl() {
        return eventCtrl;
    }

    private InviteCtrl getInviteCtrl() {
        return inviteCtrl;
    }

    private OpenDebtsCtrl getOpenDebtsCtrl() {
        return openDebtsCtrl;
    }


    private AdminPasswordCtrl getAdminPasswordCtrl() {
        return adminPasswordCtrl;
    }

    private StartScreenCtrl getStartScreenCtrl() {
        return startScreenCtrl;
    }

    private AdminCtrl getAdminCtrl() {
        return adminCtrl;
    }
    /**
     * Getter for the pie chart controller
     *
     * @return the controller
     */
    public PieChartCtrl getPieChartCtrl() {
        return pieChartCtrl;
    }
    /**
     * Setter for the pie chart controller
     *
     * @param pieChartCtrl the controller
     */
    public void setPieChartCtrl(PieChartCtrl pieChartCtrl) {
        this.pieChartCtrl = pieChartCtrl;
    }

    /**
     * Change function for style sheet choice
     *
     * @param styleSheet A shortcut to stylesheet
     */
    public void changeStyleSheet(String styleSheet) {
        allScenes.forEach(x -> x.getStylesheets().clear());
        allScenes.forEach(x -> x.getStylesheets().add(styleSheet));
    }
}