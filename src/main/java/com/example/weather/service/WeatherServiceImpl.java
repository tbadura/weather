package com.example.weather.service;

import com.example.weather.model.Weather;
import com.example.weather.model.WeatherError;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.cedarsoftware.io.JsonIo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;

/**
 * Weather API implementation of weather service
 */
@Service
public class WeatherServiceImpl implements WeatherService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private static final int STATUS_OK = 200;

    @Value("${weather.api.key}")
    private String apiKey;

    /**
     * Get the weather current conditions
     *
     * @return Weather object or <code>null</code> if connection error
     * @throws RuntimeException if weather service returns error in JSON response body
     */
    @Override
    public Weather getWeather(String locationQuery) {
        Weather weather = null;
        try {
            String encodedLocationQuery = URLEncoder.encode(locationQuery, StandardCharsets.UTF_8);
            String endpoint = String.format("https://api.weatherapi.com/v1/current.json?key=%s&q=%s&aqi=no", apiKey, encodedLocationQuery);
            logger.debug("*** Calling Weather API web service with location query {}", locationQuery);

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .header("Accept", "application/json")
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != STATUS_OK) {
                logger.error("Failure on GET {} : Status Code: {} : Body: {}", endpoint.replace(apiKey, "***"), response.statusCode(), response.body());
                ObjectMapper om = new ObjectMapper();
                WeatherError weatherError = om.readValue(response.body(), WeatherError.class);
                String serviceErrorMessage = weatherError.getError().getMessage();
                throw new RuntimeException("Error returned by weather service: " + serviceErrorMessage);
            }

            String jsonText = JsonIo.formatJson(response.body());
            logger.debug(jsonText);

            ObjectMapper om = new ObjectMapper();
            weather = om.readValue(jsonText, Weather.class);

        } catch (IOException | InterruptedException e) {
            logger.error("Error connecting to weather service: ", e);
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt(); // Restore interrupted status safely
            }
        }
        return weather;
    }
}
