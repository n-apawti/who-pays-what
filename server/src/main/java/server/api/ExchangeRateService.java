package server.api;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/exchange")
public class ExchangeRateService {

    /**
     * Converts a specified currency to its equivalent value in EUR.
     *
     * @param cur the chosen currency
     * @return The equivalent value of the specified currency in EUR.
     * @throws IllegalArgumentException If the specified currency is not supported.
     */
    public double converter(String cur) {
        String apiKey = "0675204ed5f04c26a9469a5510af6a08";
        String apiUrl = "https://openexchangerates.org/api/latest.json?app_id=" + apiKey;

        try {
            // Make GET request to Open Exchange Rates API
            HttpURLConnection connection = (HttpURLConnection) new URL(apiUrl).openConnection();
            connection.setRequestMethod("GET");

            // Read response
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            // Parse JSON response
            JSONObject jsonResponse = new JSONObject(response.toString());

            // Extract exchange rates
            JSONObject rates = jsonResponse.getJSONObject("rates");
            double usdToEurRate = rates.getDouble("EUR"); // Example: USD to EUR rate
            double eurToUsdRate = 1 / usdToEurRate; // Example: EUR to USD rate
            double usdToChfRate = rates.getDouble("CHF"); // Example: USD to CHF rate
            double chfToUsdRate = 1 / usdToChfRate; // Example: CHF to USD rate
            double chfToEurRate = usdToEurRate / usdToChfRate; // Example: CHF to EUR rate

            // Now you can use the exchange rates to convert amounts as needed
            if(cur.equals("USD")) {
                return usdToEurRate;
            } else if(cur.equals("CHF")) {
                return chfToEurRate;
            } else {
                return 0;
            }

        } catch (IOException | JSONException e) {
            e.printStackTrace(); // Handle exceptions appropriately
        }
        return 0;
    }

    /**
     * Converter for USD to EUR
     *
     * @return The equivalent amount of USD in EUR
     */
    @GetMapping("/usd")
    public double convertUSDToEUR() {
        return converter("USD");
    }

    /**
     * Converter for CHF
     *
     * @return The equivalent amount of CHF in EUR
     */
    @GetMapping("/chf")
    public double convertCHFToEUR() {
        return converter("CHF");
    }


    /**
     * Converts a specified currency to its equivalent value in EUR in the given date.
     *
     * @param cur the chosen currency
     * @param date the date of the exchange rate
     * @return The equivalent value of the specified currency in EUR.
     * @throws IllegalArgumentException If the specified currency is not supported.
     */
    public double converter(String cur, LocalDate date) {
        String apiKey = "0675204ed5f04c26a9469a5510af6a08";
        String formattedDate = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String apiUrl = "https://openexchangerates.org/api/historical/" + formattedDate + ".json?app_id=" + apiKey+"&base=USD";

        try {
            // Make GET request to Open Exchange Rates API
            HttpURLConnection connection = (HttpURLConnection) new URL(apiUrl).openConnection();
            connection.setRequestMethod("GET");

            // Read response
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            // Parse JSON response
            JSONObject jsonResponse = new JSONObject(response.toString());

            // Extract exchange rates
            JSONObject rates = jsonResponse.getJSONObject("rates");

            double usdToEurRate = rates.getDouble("EUR"); // Example: USD to EUR rate
            double eurToUsdRate = 1 / usdToEurRate; // Example: EUR to USD rate
            double usdToChfRate = rates.getDouble("CHF"); // Example: USD to CHF rate
            double chfToUsdRate = 1 / usdToChfRate; // Example: CHF to USD rate
            double chfToEurRate = usdToEurRate / usdToChfRate; // Example: CHF to EUR rate


            // Now you can use the exchange rates to convert amounts as needed
            if (cur.equals("USD")) {
                return usdToEurRate;
            } else if (cur.equals("CHF")) {
                return chfToEurRate;
            } else {
                return 0;
            }

        } catch (IOException e) {
            e.printStackTrace(); // Handle exceptions appropriately
        }
        return 0;
    }

    /**
     * Converter for USD to EUR in the given date
     *
     * @param date the date as a String of the exchange rate
     * @return The equivalent amount of USD in EUR
     */
    @GetMapping("/usd/{date}")
    public double convertUSDtoEURbyDate(@PathVariable String date) {
        return converter("USD", LocalDate.parse(date));
    }

    /**
     * Converter for CHF to EUR in the given date
     *
     * @param date the date as a String of the exchange rate
     * @return The equivalent amount of CHF in EUR
     */
    @GetMapping("/chf/{date}")
    public double convertCHFToEURbyDate(@PathVariable String date) {
        return converter("CHF", LocalDate.parse(date));
    }
}
