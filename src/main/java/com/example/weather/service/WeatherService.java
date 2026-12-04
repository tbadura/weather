package com.example.weather.service;

import com.example.weather.model.Weather;

/**
 * Weather Service interface.
 */
public interface WeatherService {

    /**
     * Get the current weather conditions
     *
     * @param locationQuery ZIP/postal code or another WeatherAPI location query, such as <code>auto:ip</code>
     * @return Weather object or <code>null</code> if connection error
     */
    Weather getWeather(String locationQuery);
}

