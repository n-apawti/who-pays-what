package client.scenes;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Text;
import java.awt.event.ActionEvent;
import java.io.*;
import java.util.Objects;
import java.util.Properties;

public class UserSettingsCtrl {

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

    /**
     * Save the settings after clicking button
     * @param e
     */
    public void saveSettings(ActionEvent e) {
        language = ((RadioButton) languageGroup.getSelectedToggle()).getText();
        currency = ((RadioButton) currencyGroup.getSelectedToggle()).getText();
        if (((RadioButton) colorSchemeGroup.getSelectedToggle()).getText().equals("Default")) {
            colorScheme = "AppStyleSheet.css";
        } else {
            colorScheme = "ColorBlindStyleSheet.css";
        }
        writeConfig();
        System.out.println("Language: " + language);
        System.out.println("Currency: " + currency);
        System.out.println("Color Scheme: " + colorScheme);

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