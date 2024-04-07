package client.scenes;

import client.utils.ServerConfig;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Text;

import java.io.*;
import java.util.Locale;
import java.util.Properties;
import java.util.ResourceBundle;

import static client.scenes.MainCtrl.writeToConfig;

public class UserSettingsCtrl {
    @FXML
    public RadioButton bnwRadioButton;

    @Inject
    public UserSettingsCtrl(ServerUtils server, MainCtrl mainCtrl, ServerConfig config) {
        this.server = server;
        this.mainCtrl = mainCtrl;
        this.config = config;
    }

    private final ServerUtils server;

    private final ServerConfig config;
    private MainCtrl mainCtrl;
    private final ToggleGroup currencyGroup = new ToggleGroup();
    @FXML
    private AnchorPane root;

    private String language;
    private String colorScheme;
    private String currency;

    @FXML
    private Text userPreferencesText;
    @FXML
    private Text languageText;
    @FXML
    private Text currencyText;
    @FXML
    private Text colorsText;

    @FXML
    private RadioButton englishRadioButton;

    @FXML
    private RadioButton dutchRadioButton;

    @FXML
    private RadioButton eurRadioButton;

    @FXML
    private RadioButton usdRadioButton;

    @FXML
    private RadioButton chfRadioButton;

    @FXML
    private RadioButton defaultRadioButton;

    @FXML
    private RadioButton colorblindRadioButton;

    @FXML
    private TextField serverUrlText;

    @FXML
    private Button connectButton;

    @FXML
    private Text domainText;

    @FXML
    private Text connectionText;

    @FXML
    private Text noConnectionText;

    @FXML
    private Text changedConnectionText;
    @FXML
    private Button saveButton;
    ResourceBundle bundle = ResourceBundle.getBundle("bundles.language", Locale.getDefault());

    /**
     * Only added for testing purposes
     */
    public UserSettingsCtrl(){
        config = null;
        server = null;
    }

    /**
     * Initialize the page for settings
     */
    @FXML
    public void initialize() {
        eurRadioButton.setToggleGroup(currencyGroup);
        usdRadioButton.setToggleGroup(currencyGroup);
        chfRadioButton.setToggleGroup(currencyGroup);

        englishRadioButton.setSelected(true);
        eurRadioButton.setSelected(true);
        defaultRadioButton.setSelected(true);
    }

    public void refresh(){
        connectionText.setVisible(false);
        noConnectionText.setVisible(false);
        changedConnectionText.setVisible(false);
        serverUrlText.setText("");
    }

    public void updateLanguage(ResourceBundle bundle) {
        userPreferencesText.setText(bundle.getString("userPreferencesText"));
        languageText.setText(bundle.getString("languageText"));
        currencyText.setText(bundle.getString("currencyText"));
        colorsText.setText(bundle.getString("colorsText"));
        englishRadioButton.setText(bundle.getString("englishRadioButton"));
        dutchRadioButton.setText(bundle.getString("dutchRadioButton"));
        defaultRadioButton.setText(bundle.getString("defaultRadioButton"));
        colorblindRadioButton.setText(bundle.getString("colorblindRadioButton"));
        bnwRadioButton.setText(bundle.getString("bnwRadioButton"));
        saveButton.setText(bundle.getString("saveButton"));
        connectionText.setText(bundle.getString("connectionText"));
        noConnectionText.setText(bundle.getString("noConnectionText"));
        connectButton.setText(bundle.getString("connectButton"));
        domainText.setText(bundle.getString("domainText"));
        changedConnectionText.setText(bundle.getString("changedConnectionText"));

    }

    public void setMainCtrl(MainCtrl mainCtrl){
        this.mainCtrl = mainCtrl;
    }

    public void handleSave() {
        saveSettings();
    }

    /**
     * Save the settings after clicking button
     */
    @FXML
    public void saveSettings() {
        try {
            if(englishRadioButton.isSelected()) language = "English";
            if(dutchRadioButton.isSelected()) language = "Dutch";
            currency = ((RadioButton) currencyGroup.getSelectedToggle()).getText();
            String selectedSchema = "";
            if(defaultRadioButton.isSelected()) selectedSchema = "Default";
            if(colorblindRadioButton.isSelected()) selectedSchema = "Colorblind";
            if(bnwRadioButton.isSelected()) selectedSchema = "BlackAndWhite";

            saveStyleSheet(selectedSchema);
            writeToConfig("Language", language);
            writeToConfig("Currency", currency);
            writeToConfig("ColorScheme", colorScheme);

            Locale locale = Locale.ENGLISH;
            if (language.equals("Dutch")) {
                locale = Locale.forLanguageTag("nl-NL");
            }
            ResourceBundle resourceBundle = ResourceBundle.getBundle("bundles.language", locale);
            mainCtrl.updateLanguage(resourceBundle);

            handleBackToStartPage();
            System.out.println("Language: " + language);
            System.out.println("Currency: " + currency);
            System.out.println("Color Scheme: " + colorScheme);
        }catch (Exception e){
            changedConnectionText.setVisible(true);
        }
    }

    public void saveStyleSheet(String selectedScheme) {
        String temp = colorScheme;
        if (selectedScheme.equals("Default")) {
            colorScheme = "/client/scenes/AppStyleSheet.css";
        } else if (selectedScheme.equals("Colorblind")){
            colorScheme = "/client/scenes/ColorBlindStyleSheet.css";
        } else if (selectedScheme.equals("BlackAndWhite")){
            colorScheme = "/client/scenes/BlackAndWhiteStyleSheet.css";
        }
        if(temp ==null || !temp.equals(colorScheme)){
            mainCtrl.changeStyleSheet(colorScheme);
        }
    }

    private void handleBackToStartPage() {
       mainCtrl.showStartScreen();
    }

    /**
     * Writer for a config file
     */
    public void writeConfig() {
        String tempoUrl = config.getServer();
        String eventCode1 = config.getEventCodes().get(0);
        String eventCode2 = config.getEventCodes().get(1);
        String eventCode3 = config.getEventCodes().get(2);
        String eventCode4 = config.getEventCodes().get(3);
        String eventCode5 = config.getEventCodes().get(4);
        String eventCode6 = config.getEventCodes().get(5);
        File appConfig = new File("config.txt");

        try (FileOutputStream outputStream = new FileOutputStream(appConfig);
             Writer writer = new OutputStreamWriter(outputStream, "UTF-8")) {
            Properties prop = new Properties();
            prop.setProperty("Language", language);
            prop.setProperty("Currency", currency);
            prop.setProperty("ColorScheme", colorScheme);
            prop.setProperty("splitty.server.url",tempoUrl);
            prop.setProperty("EventCode1", eventCode1);
            prop.setProperty("EventCode2", eventCode2);
            prop.setProperty("EventCode3", eventCode3);
            prop.setProperty("EventCode4", eventCode4);
            prop.setProperty("EventCode5", eventCode5);
            prop.setProperty("EventCode6", eventCode6);

            prop.store(writer, null);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public void connectUrl(){
        if(config.serverExist(serverUrlText.getText())){
            noConnectionText.setVisible(false);
            connectionText.setVisible(true);
            String tempoLanguage = config.getLanguage();
            String tempoCurrency = config.getCurrency();
            String tempoColorScheme = config.getColorScheme();
            File appConfig = new File("client/config.txt");

            try (FileOutputStream outputStream = new FileOutputStream(appConfig);
                 Writer writer = new OutputStreamWriter(outputStream, "UTF-8")) {
                Properties prop = new Properties();
                prop.setProperty("Language", tempoLanguage);
                prop.setProperty("Currency", tempoCurrency);
                prop.setProperty("ColorScheme", tempoColorScheme);
                prop.setProperty("splitty.server.url",serverUrlText.getText());

                prop.store(writer, null);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
        else{
            connectionText.setVisible(false);
            noConnectionText.setVisible(true);
        }
    }


    /**
     * Getter for language variable after save
     *
     * @return language
     */
    public String getLanguage() {
        return language;
    }

    /**
     * Getter for currency variable after save
     *
     * @return currency
     */
    public String getCurrency() {
        return currency;
    }

    /**
     * Getter for the color scheme after save
     *
     * @return color scheme
     */
    public String getColorScheme() {
        return colorScheme;
    }

}