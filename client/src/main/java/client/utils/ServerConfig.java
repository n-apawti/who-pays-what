package client.utils;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class ServerConfig {

    private static final String CONFIG_FILE = "client/config.txt";

    /**
     * Constructor for the ServerConfig
     */
    public ServerConfig() {
    }
    /**
     * Method to get the server URL
     * @return the server URL
     */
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
    /**
     * Method to get the server Language
     * @return the server Language
     */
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

    /**
     * Method to get the server EventCodes
     * @return the server EventCodes
     */
    public List<String> getEventCodes(){
        List<String> eventCodes=new ArrayList<>();
        eventCodes.add("null");
        eventCodes.add("null");
        eventCodes.add("null");
        eventCodes.add("null");
        eventCodes.add("null");
        eventCodes.add("null");


        Properties prop = new Properties();
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            prop.load(input);
            for(int i = 1; i <= 6; i++){
                if(prop.getProperty("EventCode"+i) != null){
                    eventCodes.set(i-1,prop.getProperty("EventCode"+i));
                }
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        return eventCodes;
    }

    /**
     * Method to get the server Currency
     * @return the server Currency
     */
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
    /**
     * Method to get the server ColorScheme
     * @return the server ColorScheme
     */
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

    /**
     * Method to see if the server exists
     * @param urlString the server url
     * @return the server url
     */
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
