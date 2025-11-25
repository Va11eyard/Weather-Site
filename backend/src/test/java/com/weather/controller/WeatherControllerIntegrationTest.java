package com.weather.controller;

import com.weather.dto.ForecastResponse;
import com.weather.dto.WeatherResponse;
import com.weather.exception.CityNotFoundException;
import com.weather.exception.InvalidInputException;
import com.weather.service.WeatherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WeatherController.class)
class WeatherControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private WeatherService weatherService;
    
    @Test
    void getCurrentWeather_WithValidCity_ShouldReturn200AndWeatherData() throws Exception {
        // Given
        String cityName = "London";
        WeatherResponse mockResponse = createMockWeatherResponse();
        
        when(weatherService.getCurrentWeather(cityName)).thenReturn(mockResponse);
        
        // When & Then
        mockMvc.perform(get("/api/weather/current")
                        .param("city", cityName))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.cityName").value("London"))
                .andExpect(jsonPath("$.country").value("GB"))
                .andExpect(jsonPath("$.temperature").value(15.0))
                .andExpect(jsonPath("$.temperatureFahrenheit").value(59.0))
                .andExpect(jsonPath("$.humidity").value(70))
                .andExpect(jsonPath("$.windSpeed").value(5.5));
    }
    
    @Test
    void getCurrentWeather_WithInvalidCity_ShouldReturn404() throws Exception {
        // Given
        String cityName = "InvalidCity123";
        
        when(weatherService.getCurrentWeather(cityName))
                .thenThrow(new CityNotFoundException(cityName));
        
        // When & Then
        mockMvc.perform(get("/api/weather/current")
                        .param("city", cityName))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.path").exists());
    }
    
    @Test
    void getCurrentWeather_WithEmptyCity_ShouldReturn400() throws Exception {
        // Given
        when(weatherService.getCurrentWeather(anyString()))
                .thenThrow(new InvalidInputException("City name cannot be empty"));
        
        // When & Then
        mockMvc.perform(get("/api/weather/current")
                        .param("city", ""))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("City name cannot be empty"));
    }
    
    @Test
    void getCurrentWeather_WithoutCityParameter_ShouldReturn400() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/weather/current"))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void getForecast_WithValidCity_ShouldReturn200AndForecastData() throws Exception {
        // Given
        String cityName = "London";
        ForecastResponse mockResponse = createMockForecastResponse();
        
        when(weatherService.getForecast(cityName)).thenReturn(mockResponse);
        
        // When & Then
        mockMvc.perform(get("/api/weather/forecast")
                        .param("city", cityName))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.cityName").value("London"))
                .andExpect(jsonPath("$.country").value("GB"))
                .andExpect(jsonPath("$.forecasts").isArray());
    }
    
    @Test
    void getForecast_WithInvalidCity_ShouldReturn404() throws Exception {
        // Given
        String cityName = "InvalidCity123";
        
        when(weatherService.getForecast(cityName))
                .thenThrow(new CityNotFoundException(cityName));
        
        // When & Then
        mockMvc.perform(get("/api/weather/forecast")
                        .param("city", cityName))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }
    
    @Test
    void getForecast_WithEmptyCity_ShouldReturn400() throws Exception {
        // Given
        when(weatherService.getForecast(anyString()))
                .thenThrow(new InvalidInputException("City name cannot be empty"));
        
        // When & Then
        mockMvc.perform(get("/api/weather/forecast")
                        .param("city", ""))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }
    
    @Test
    void getCurrentWeather_ResponseShouldHaveCorrectStructure() throws Exception {
        // Given
        String cityName = "Paris";
        WeatherResponse mockResponse = createMockWeatherResponse();
        
        when(weatherService.getCurrentWeather(cityName)).thenReturn(mockResponse);
        
        // When & Then
        mockMvc.perform(get("/api/weather/current")
                        .param("city", cityName))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cityName").exists())
                .andExpect(jsonPath("$.country").exists())
                .andExpect(jsonPath("$.temperature").exists())
                .andExpect(jsonPath("$.temperatureFahrenheit").exists())
                .andExpect(jsonPath("$.feelsLike").exists())
                .andExpect(jsonPath("$.feelsLikeFahrenheit").exists())
                .andExpect(jsonPath("$.humidity").exists())
                .andExpect(jsonPath("$.pressure").exists())
                .andExpect(jsonPath("$.windSpeed").exists())
                .andExpect(jsonPath("$.windDirection").exists())
                .andExpect(jsonPath("$.weatherCondition").exists())
                .andExpect(jsonPath("$.weatherDescription").exists())
                .andExpect(jsonPath("$.weatherIcon").exists())
                .andExpect(jsonPath("$.sunrise").exists())
                .andExpect(jsonPath("$.sunset").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }
    
    @Test
    void getForecast_ResponseShouldHaveCorrectStructure() throws Exception {
        // Given
        String cityName = "Berlin";
        ForecastResponse mockResponse = createMockForecastResponse();
        
        when(weatherService.getForecast(cityName)).thenReturn(mockResponse);
        
        // When & Then
        mockMvc.perform(get("/api/weather/forecast")
                        .param("city", cityName))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cityName").exists())
                .andExpect(jsonPath("$.country").exists())
                .andExpect(jsonPath("$.forecasts").exists())
                .andExpect(jsonPath("$.forecasts").isArray());
    }
    
    private WeatherResponse createMockWeatherResponse() {
        return WeatherResponse.builder()
                .cityName("London")
                .country("GB")
                .temperature(15.0)
                .temperatureFahrenheit(59.0)
                .feelsLike(14.0)
                .feelsLikeFahrenheit(57.2)
                .tempMin(13.0)
                .tempMax(17.0)
                .humidity(70)
                .pressure(1013)
                .windSpeed(5.5)
                .windDirection(180)
                .weatherCondition("Clear")
                .weatherDescription("clear sky")
                .weatherIcon("01d")
                .sunrise(1699999000L)
                .sunset(1700040000L)
                .timestamp(1700000000L)
                .build();
    }
    
    private ForecastResponse createMockForecastResponse() {
        return ForecastResponse.builder()
                .cityName("London")
                .country("GB")
                .forecasts(new ArrayList<>())
                .build();
    }
}
