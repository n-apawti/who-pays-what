package client.utils;

import java.io.*;
import java.util.Properties;

public class ServerConfig {

    private static final String CONFIG_FILE = "client/src/main/resources/config.properties";

    public ServerConfig() {
    }

    public String getServer() {
        Properties prop = new Properties();
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            prop.load(input);
            return prop.getProperty("splitty.server.url");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    private void writeServer(String url) {
        Properties prop = new Properties();
        if (url == null) {
            return;
        }
        prop.setProperty("splitty.server.url", url);

        try (OutputStream output = new FileOutputStream(CONFIG_FILE)) {
            prop.store(output, null);
        } catch (IOException ex) {
            ex.printStackTrace();
        }

    }
}
