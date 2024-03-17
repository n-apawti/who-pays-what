package client.scenes;

import client.MyFXML;
import client.MyModule;
import com.google.inject.Injector;

import static com.google.inject.Guice.createInjector;

public class UserSettingsCtrl {
    private static final Injector INJECTOR = createInjector(new MyModule());
    private static final MyFXML FXML = new MyFXML(INJECTOR);

    

}
