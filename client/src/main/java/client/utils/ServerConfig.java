package client.utils;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Properties;

public class ServerConfig {

    private static final String CONFIG_FILE = "client/config.txt";

    public ServerConfig() {
    }

    public String getServer() {
        Properties prop = new Properties();
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            prop.load(input);
            if(prop.getProperty("splitty.server.url") != null){
                return prop.getProperty("splitty.server.url");
            }
            else{
                return "localhost:8080";
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public String getLanguage(){
        Properties prop = new Properties();
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            prop.load(input);
            if(prop.getProperty("Language") != null){
                return prop.getProperty("Language");
            }
            else{
                return "English";
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public String getCurrency(){
        Properties prop = new Properties();
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            prop.load(input);
            if(prop.getProperty("Currency") != null){
                return prop.getProperty("Currency");
            }
            else{
                return "EUR";
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public String getColorScheme(){
        Properties prop = new Properties();
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            prop.load(input);
            if(prop.getProperty("ColorScheme") != null){
                return prop.getProperty("ColorScheme");
            }
            else{
                return "AppStyleSheet.css";
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        return null;
    }


    public boolean serverExist(String urlString){
        try{
            URL url = new URL("http://"+urlString);
            HttpURLConnection huc = (HttpURLConnection) url.openConnection();

            int responseCode = huc.getResponseCode();
            return responseCode>=200 && responseCode<=399;
        } catch (IOException e) {
            return false;
        }

    }

}
