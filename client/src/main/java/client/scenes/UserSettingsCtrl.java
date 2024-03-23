package client.scenes;
import client.MyFXML;
import client.MyModule;
import com.google.inject.Injector;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.awt.event.ActionEvent;
import java.io.*;
import java.util.Objects;
import java.util.Properties;

import static com.google.inject.Guice.createInjector;

public class UserSettingsCtrl {
    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);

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
    private Button saveButton;

    /**
     * Initialize the page for settings
     */
    @FXML
    public void initialize() {
//        englishRadioButton.setToggleGroup(languageGroup);
//        dutchRadioButton.setToggleGroup(languageGroup);
//
//        eurRadioButton.setToggleGroup(currencyGroup);
//        usdRadioButton.setToggleGroup(currencyGroup);
//        chfRadioButton.setToggleGroup(currencyGroup);
//
//        defaultRadioButton.setToggleGroup(colorSchemeGroup);
//        colorblindRadioButton.setToggleGroup(colorSchemeGroup);
//
//        englishRadioButton.setSelected(true);
//        eurRadioButton.setSelected(true);
//        defaultRadioButton.setSelected(true);
    }

    public void handleSave(){
        saveSettings();
    }
    /**
     * Save the settings after clicking button
     */
    @FXML
    public void saveSettings() {
        language = ((RadioButton) languageGroup.getSelectedToggle()).getText();
        currency = ((RadioButton) currencyGroup.getSelectedToggle()).getText();
        if (((RadioButton) colorSchemeGroup.getSelectedToggle()).getText().equals("Default")) {
            colorScheme = "AppStyleSheet.css";
        } else {
            colorScheme = "ColorBlindStyleSheet.css";
        }
        writeConfig();
        handleBackToStartPage();
        System.out.println("Language: " + language);
        System.out.println("Currency: " + currency);
        System.out.println("Color Scheme: " + colorScheme);

    }

    private void handleBackToStartPage() {
        try {
            // Load the Event page FXML file
            var startScreenRoot = FXML.load(StartScreenCtrl.class, "client", "scenes", "StartScreen.fxml");

            // Get the controller instance of the Event page
            StartScreenCtrl startScreenCtrl = (StartScreenCtrl) startScreenRoot.getKey();

            // Create a new scene with the loaded root node
            var startScreenScene = new Scene(startScreenRoot.getValue());
            startScreenScene.getStylesheets().add(StartScreenCtrl.class.getResource("AppStyleSheet.css").toExternalForm());


            // Get the stage from the current scene
            var stage = (Stage) userPreferencesText.getScene().getWindow();

            // Set the new scene to the stage
            stage.setScene(startScreenScene);

            // Optionally, set the title of the stage
            stage.setTitle("Start Page");

            // Show the stage
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Writer for a config file
     */
    public void writeConfig() {
        File appConfig = new File("config.txt");

        try (FileOutputStream outputStream = new FileOutputStream(appConfig);
            Writer writer = new OutputStreamWriter(outputStream, "UTF-8")) {
            Properties prop = new Properties();
            prop.setProperty("Language", getlanguage());
            prop.setProperty("Currency", getcurrency());
            prop.setProperty("ColorScheme", getcolorScheme());
            prop.store(writer, null);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Getter for language variable after save
     * @return language
     */
    public String getlanguage() {
        return language;
    }

    /**
     * Getter for currency variable after save
     * @return currency
     */
    public String getcurrency() {
        return currency;
    }

    /**
     * Getter for the color scheme after save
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