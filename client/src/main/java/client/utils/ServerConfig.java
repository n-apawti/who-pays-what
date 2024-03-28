package client.utils;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Properties;

public class ServerConfig {

    private static final String CONFIG_FILE = "src/main/resources/config.properties";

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

    public void writeServer(String url) {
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
    public boolean serverExist(String urlString){
        try{
            URL url = new URL(urlString);
            HttpURLConnection huc = (HttpURLConnection) url.openConnection();

            int responseCode = huc.getResponseCode();
            return responseCode>=200 && responseCode<=399;
        } catch (IOException e) {
            return false;
        }

    }

}
