package client.scenes;

import client.MyFXML;
import client.MyModule;
import com.google.inject.Injector;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Text;

import javax.swing.*;
import java.awt.event.ActionEvent;

import static com.google.inject.Guice.createInjector;

public class UserSettingsCtrl {
    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);

    @FXML
    private AnchorPane root;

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

    @FXML
    private ToggleGroup LanguageGroup;

    @FXML
    private ToggleGroup CurrencyGroup;

    @FXML
    private ToggleGroup ColorSchemeGroup;

    @FXML
    public void initialize() {
        englishRadioButton.setSelected(true);
        eurRadioButton.setSelected(true);
        defaultRadioButton.setSelected(true);
    }

    public void saveSettings(ActionEvent e) {
        String language = ((RadioButton) LanguageGroup.getSelectedToggle()).getText();
        String currency = ((RadioButton) CurrencyGroup.getSelectedToggle()).getText();
        String colorScheme = ((RadioButton) ColorSchemeGroup.getSelectedToggle()).getText();

        System.out.println("Language: " + language);
        System.out.println("Currency: " + currency);
        System.out.println("Color Scheme: " + colorScheme);
    }
}
