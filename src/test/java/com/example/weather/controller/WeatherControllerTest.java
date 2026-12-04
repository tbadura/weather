package com.example.weather.controller;

import com.example.weather.service.WeatherService;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class WeatherControllerTest {

    @Test
    void usesAutomaticLocationWhenZipCodeIsMissingOrBlank() {
        WeatherService weatherService = mock(WeatherService.class);
        WeatherController controller = new WeatherController(weatherService);
        ExtendedModelMap model = new ExtendedModelMap();

        controller.home(Locale.US, model, null);
        controller.home(Locale.US, model, "   ");

        verify(weatherService, times(2)).getWeather("auto:ip");
        assertThat(model.getAttribute("zipCode")).isEqualTo("");
    }

    @Test
    void usesEnteredZipCodeAsLocationQuery() {
        WeatherService weatherService = mock(WeatherService.class);
        WeatherController controller = new WeatherController(weatherService);
        ExtendedModelMap model = new ExtendedModelMap();

        controller.home(Locale.US, model, "  10001  ");

        verify(weatherService).getWeather("10001");
        assertThat(model.getAttribute("zipCode")).isEqualTo("10001");
    }
}