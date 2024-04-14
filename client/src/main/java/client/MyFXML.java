/*
 * Copyright 2021 Delft University of Technology
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package client;

import com.google.inject.Injector;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.util.Builder;
import javafx.util.BuilderFactory;
import javafx.util.Callback;
import javafx.util.Pair;

import java.io.FileInputStream;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;
import java.util.ResourceBundle;

public class MyFXML {

    private Injector injector;

    /**
     * Constructor for MyFXML
     * @param injector
     */
    public MyFXML(Injector injector) {
        this.injector = injector;
    }

    /**
     * Method to load a FXML file
     * @param <T>
     * @param c
     * @param parts
     * @return a Pair of T and Parent
     */
    public <T> Pair<T, Parent> load(Class<T> c, String... parts) {
        try {
            ResourceBundle bundle = ResourceBundle.getBundle("bundles.language", Locale.of(getLanguage()));
            var loader = new FXMLLoader(getLocation(parts), bundle,
                    null, new MyFactory(), StandardCharsets.UTF_8);
            Parent parent = loader.load();
            T ctrl = loader.getController();
            return new Pair<>(ctrl, parent);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    /**
     * Method to get the language from the config file chosen by the user
     * @return a String with the language
     */
    public String getLanguage() {
        String language = "en";
        Properties properties = new Properties();
        try (FileInputStream inputStream = new FileInputStream("client/config.txt")) {
            properties.load(inputStream);
            language = properties.getProperty("Language");
        } catch (IOException e) {
            e.printStackTrace();
        }
        if(language == null){
            language = "en";
        }
        if(language.equals("Dutch")){
            language = "nl";
        }else if(language.equals("English")){
            language = "en";
        }
        return language;
    }


    /**
     * Method to get the location of a FXML file
     * @param parts
     * @return a URL
     */
    private URL getLocation(String... parts) {
        var path = Path.of("", parts).toString();
        return MyFXML.class.getClassLoader().getResource(path);
    }

    /**
     * Class to create a factory for the FXML loader
     */
    private class MyFactory implements BuilderFactory, Callback<Class<?>, Object> {

        @Override
        @SuppressWarnings("rawtypes")
        public Builder<?> getBuilder(Class<?> type) {
            return new Builder() {
                @Override
                public Object build() {
                    return injector.getInstance(type);
                }
            };
        }

        /**
         * Method to call the factory
         * @param type
         * @return an Object
         */
        @Override
        public Object call(Class<?> type) {
            return injector.getInstance(type);
        }
    }
}