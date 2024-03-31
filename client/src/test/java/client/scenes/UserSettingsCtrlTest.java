package client.scenes;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.io.FileNotFoundException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserSettingsCtrlTest {
    @Mock
    private MainCtrl mainCtrl;
    private UserSettingsCtrl userSettingsCtrl;

    @BeforeEach
    public void setup(){
        userSettingsCtrl = new UserSettingsCtrl();
    }
//    @RepeatedTest(15)
//    public void saveStyleSheetTest(){
//        int random = (int) (Math.random()*4);
//        String selectedScheme;
//        String url;
//        if(random == 0){
//            selectedScheme = "Default";
//            url = "/client/scenes/AppStyleSheet.css";
//        } else if (random == 1) {
//            selectedScheme = "ColorBlind";
//            url = "/client/scenes/ColorBlindStyleSheet.css";
//        } else if (random == 2) {
//            selectedScheme = "BlackAndWhite";
//            url = "/client/scenes/BlackAndWhiteStyleSheet.css";
//        } else {
//            selectedScheme ="RandomString";
//            assertThrows(NullPointerException.class, () -> {
//                userSettingsCtrl.saveStyleSheet(selectedScheme);
//            });
//            return;
//        }
//        doThrow(new RuntimeException()).when(mainCtrl).changeStyleSheet(url);
//
//        assertThrows(RuntimeException.class, () -> {
//            userSettingsCtrl.saveStyleSheet(selectedScheme);
//        });
//    }

}