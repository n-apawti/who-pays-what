package server.api;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;

import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/exchange")
public class ExchangeRateService {

    public double converter(String cur) {
        String apiKey = "fb30bedcff0940c68d2b18dc69a6e150";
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

    @GetMapping("/usd")
    public double USDToEUR() {
        return converter("USD");
    }

    @GetMapping("/chf")
    public double CHFToEUR() {
        return converter("CHF");
    }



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

    @GetMapping("/usd/{date}")
    public double USDtoEURbyDate(@PathVariable String date) {
        return converter("USD", LocalDate.parse(date));
    }
    @GetMapping("/chf/{date}")
    public double CHFToEURbyDate(@PathVariable String date) {
        return converter("CHF", LocalDate.parse(date));
    }
}
