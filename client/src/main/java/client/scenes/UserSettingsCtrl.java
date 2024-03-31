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
import java.util.Objects;
import java.util.Properties;
import java.util.ResourceBundle;

public class UserSettingsCtrl {
    @Inject
    public UserSettingsCtrl(ServerUtils server, MainCtrl mainCtrl, ServerConfig config) {
        this.server = server;
        this.mainCtrl = mainCtrl;
        this.config = config;
    }

    private final ServerUtils server;

    private final ServerConfig config;
    private final MainCtrl mainCtrl;

    private final ToggleGroup languageGroup = new ToggleGroup();
    private final ToggleGroup currencyGroup = new ToggleGroup();
    private final ToggleGroup colorSchemeGroup = new ToggleGroup();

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
     * Initialize the page for settings
     */
    @FXML
    public void initialize() {
        englishRadioButton.setToggleGroup(languageGroup);
        dutchRadioButton.setToggleGroup(languageGroup);

        eurRadioButton.setToggleGroup(currencyGroup);
        usdRadioButton.setToggleGroup(currencyGroup);
        chfRadioButton.setToggleGroup(currencyGroup);

        defaultRadioButton.setToggleGroup(colorSchemeGroup);
        colorblindRadioButton.setToggleGroup(colorSchemeGroup);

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
        saveButton.setText(bundle.getString("saveButton"));
        connectionText.setText(bundle.getString("connectionText"));
        noConnectionText.setText(bundle.getString("noConnectionText"));
        connectButton.setText(bundle.getString("connectButton"));
        domainText.setText(bundle.getString("domainText"));
        changedConnectionText.setText(bundle.getString("changedConnectionText"));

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
            language = ((RadioButton) languageGroup.getSelectedToggle()).getText();
            currency = ((RadioButton) currencyGroup.getSelectedToggle()).getText();
            if (((RadioButton) colorSchemeGroup.getSelectedToggle()).getText().equals("Default")) {
                colorScheme = "AppStyleSheet.css";
            } else {
                colorScheme = "ColorBlindStyleSheet.css";
            }
            writeConfig();

            Locale locale = Locale.ENGLISH;
            if (language.equals("Dutch")) {
                locale = Locale.forLanguageTag("nl-NL");
            } else if (language.equals("English")) {
                locale = Locale.ENGLISH;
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

    private void handleBackToStartPage() {
       mainCtrl.showStartScreen();
    }

    /**
     * Writer for a config file
     */
    public void writeConfig() {
        String tempoUrl = config.getServer();
        File appConfig = new File("config.txt");

        try (FileOutputStream outputStream = new FileOutputStream(appConfig);
             Writer writer = new OutputStreamWriter(outputStream, "UTF-8")) {
            Properties prop = new Properties();
            prop.setProperty("Language", getlanguage());
            prop.setProperty("Currency", getcurrency());
            prop.setProperty("ColorScheme", getcolorScheme());
            prop.setProperty("splitty.server.url",tempoUrl);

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
            File appConfig = new File("config.txt");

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
    public String getlanguage() {
        return language;
    }

    /**
     * Getter for currency variable after save
     *
     * @return currency
     */
    public String getcurrency() {
        return currency;
    }

    /**
     * Getter for the color scheme after save
     *
     * @return color scheme
     */
    public String getcolorScheme() {
        return colorScheme;
    }

    /**
     * Equals method
     * @param o
     * @return
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserSettingsCtrl that = (UserSettingsCtrl) o;
        return Objects.equals(languageGroup, that.languageGroup)
                && Objects.equals(currencyGroup, that.currencyGroup)
                && Objects.equals(colorSchemeGroup, that.colorSchemeGroup)
                && Objects.equals(root, that.root)
                && Objects.equals(language, that.language)
                && Objects.equals(colorScheme, that.colorScheme)
                && Objects.equals(currency, that.currency)
                && Objects.equals(userPreferencesText, that.userPreferencesText)
                && Objects.equals(englishRadioButton, that.englishRadioButton)
                && Objects.equals(dutchRadioButton, that.dutchRadioButton)
                && Objects.equals(eurRadioButton, that.eurRadioButton)
                && Objects.equals(usdRadioButton, that.usdRadioButton)
                && Objects.equals(chfRadioButton, that.chfRadioButton)
                && Objects.equals(defaultRadioButton, that.defaultRadioButton)
                && Objects.equals(colorblindRadioButton, that.colorblindRadioButton)
                && Objects.equals(saveButton, that.saveButton);
    }
}