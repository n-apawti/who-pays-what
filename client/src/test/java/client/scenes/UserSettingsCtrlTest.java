package client.scenes;

import org.junit.jupiter.api.BeforeEach;

import org.mockito.Mock;

class UserSettingsCtrlTest {
    @Mock
    private MainCtrl mainCtrl;
    private UserSettingsCtrl userSettingsCtrl;

    @BeforeEach
    public void setup(){
        userSettingsCtrl = new UserSettingsCtrl();
    }

}