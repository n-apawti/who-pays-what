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


public class UserSettingsCtrl {
    @FXML
    private RadioButton bnwRadioButton;

    /**
     * Injected contructor for userSettingsCtrl
     *
     * @param server
     * @param mainCtrl
     * @param config
     */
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
    private String selectedScheme;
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
    private RadioButton romanianRadioButton;
    @FXML
    private RadioButton otherRadioButton;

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
    private ResourceBundle bundle =
            ResourceBundle.getBundle("bundles.language", Locale.getDefault());

    /**
     * Only added for testing purposes
     */
    public UserSettingsCtrl() {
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

    /**
     * Refresh the user Settings
     */
    public void refresh() {
        connectionText.setVisible(false);
        noConnectionText.setVisible(false);
        changedConnectionText.setVisible(false);
        serverUrlText.setText("");
    }

    /**
     * Handle the updating of language on this page
     *
     * @param bundle
     */
    public void updateLanguage(ResourceBundle bundle) {
        userPreferencesText.setText(bundle.getString("userPreferencesText"));
        languageText.setText(bundle.getString("languageText"));
        currencyText.setText(bundle.getString("currencyText"));
        colorsText.setText(bundle.getString("colorsText"));
        englishRadioButton.setText(bundle.getString("englishRadioButton"));
        dutchRadioButton.setText(bundle.getString("dutchRadioButton"));
        romanianRadioButton.setText(bundle.getString("romanianRadioButton"));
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

    /**
     * Sets the main control
     *
     * @param mainCtrl
     */
    public void setMainCtrl(MainCtrl mainCtrl) {
        this.mainCtrl = mainCtrl;
    }

    /**
     * Handling save user preferences
     */
    public void handleSave() {
        saveSettings();
    }

    //
    private void updateSelectedSchema() {
        if (defaultRadioButton.isSelected()) {
            selectedScheme = "Default";
        } else if (colorblindRadioButton.isSelected()) {
            selectedScheme = "Colorblind";
        } else if (bnwRadioButton.isSelected()) {
            selectedScheme = "BlackAndWhite";
        }
    }

    /**
     * Save the settings after clicking button
     */
    @FXML
    public void saveSettings() {
        try {
            updateSelectedSchema();
            updateLanguageAndColorScheme();
            saveStyleSheet(selectedScheme);
            mainCtrl.writeToConfig("Language", language);
            mainCtrl.writeToConfig("Currency", currency);
            mainCtrl.writeToConfig("ColorScheme", colorScheme);
            handleLocaleUpdate();
            handleBackToStartPage();
            logSettings();
        } catch (Exception e) {
            handleException();
        }
    }

    private void updateLanguageAndColorScheme() {
        if (englishRadioButton.isSelected()) {
            language = "English";
        } else if (dutchRadioButton.isSelected()) {
            language = "Dutch";
        } else if (romanianRadioButton.isSelected()) {
            language = "Romanian";
        } else if(otherRadioButton.isSelected()){
            language = "Other";
        }
        currency = ((RadioButton) currencyGroup.getSelectedToggle()).getText();
        updateSelectedSchema();
    }

    private void handleLocaleUpdate() {
        if(language.equals("Romanian")){
            Locale locale = Locale.forLanguageTag("ro-RO");
            ResourceBundle resourceBundle = ResourceBundle.getBundle("bundles.language", locale);
            mainCtrl.updateLanguage(resourceBundle);
            return;
        }
        if(language.equals("Other")){
            Locale locale = Locale.forLanguageTag("fr-FR");
            ResourceBundle resourceBundle = ResourceBundle.getBundle("bundles.language", locale);
            mainCtrl.updateLanguage(resourceBundle);
            return;
        }
        Locale locale = language.equals("Dutch") ? Locale.forLanguageTag("nl-NL") : Locale.ENGLISH;
        ResourceBundle resourceBundle = ResourceBundle.getBundle("bundles.language", locale);
        mainCtrl.updateLanguage(resourceBundle);
    }

    private void logSettings() {
        System.out.println("Language: " + language);
        System.out.println("Currency: " + currency);
        System.out.println("Color Scheme: " + colorScheme);
    }

    private void handleException() {
        changedConnectionText.setVisible(true);
    }

    /**
     * Save the style sheet
     *
     * @param selectedScheme
     */
    public void saveStyleSheet(String selectedScheme) {
        String temp = colorScheme;
        if (selectedScheme.equals("Default")) {
            colorScheme = "/client/scenes/AppStyleSheet.css";
        } else if (selectedScheme.equals("Colorblind")) {
            colorScheme = "/client/scenes/ColorBlindStyleSheet.css";
        } else if (selectedScheme.equals("BlackAndWhite")) {
            colorScheme = "/client/scenes/BlackAndWhiteStyleSheet.css";
        }
        if (temp == null || !temp.equals(colorScheme)) {
            mainCtrl.changeStyleSheet(colorScheme);
        }
    }

    /**
     * Handling back to the start page of application
     */
    private void handleBackToStartPage() {
        mainCtrl.showStartScreen();
    }

    /**
     * Connection to a custom server (localhost)
     */
    public void connectUrl() {
        if (config.serverExist(serverUrlText.getText())) {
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
                prop.setProperty("splitty.server.url", serverUrlText.getText());

                prop.store(writer, null);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        } else {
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