package com.weather.service;

import com.weather.dto.openweather.OpenWeatherCurrentResponse;
import com.weather.dto.openweather.OpenWeatherForecastResponse;
import com.weather.exception.CityNotFoundException;
import com.weather.exception.ExternalApiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OpenWeatherMapClientTest {
    
    @Mock
    private RestTemplate restTemplate;
    
    private OpenWeatherMapClient client;
    
    private static final String API_KEY = "test-api-key";
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5";
    
    @BeforeEach
    void setUp() {
        client = new OpenWeatherMapClient(restTemplate, API_KEY, BASE_URL);
    }
    
    @Test
    void fetchCurrentWeather_WithValidCity_ShouldReturnWeatherData() {
        // Given
        String cityName = "London";
        OpenWeatherCurrentResponse mockResponse = createMockCurrentResponse();
        
        when(restTemplate.getForObject(anyString(), eq(OpenWeatherCurrentResponse.class)))
                .thenReturn(mockResponse);
        
        // When
        OpenWeatherCurrentResponse result = client.fetchCurrentWeather(cityName);
        
        // Then
        assertNotNull(result);
        assertEquals("London", result.getName());
    }
    
    @Test
    void fetchCurrentWeather_WithInvalidCity_ShouldThrowCityNotFoundException() {
        // Given
        String cityName = "InvalidCity123";
        
        when(restTemplate.getForObject(anyString(), eq(OpenWeatherCurrentResponse.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));
        
        // When & Then
        assertThrows(CityNotFoundException.class, () -> client.fetchCurrentWeather(cityName));
    }
    
    @Test
    void fetchCurrentWeather_WithUnauthorized_ShouldThrowExternalApiException() {
        // Given
        String cityName = "London";
        
        when(restTemplate.getForObject(anyString(), eq(OpenWeatherCurrentResponse.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.UNAUTHORIZED));
        
        // When & Then
        ExternalApiException exception = assertThrows(ExternalApiException.class, 
                () -> client.fetchCurrentWeather(cityName));
        assertTrue(exception.getMessage().contains("Invalid API key"));
    }
    
    @Test
    void fetchCurrentWeather_WithRateLimitExceeded_ShouldThrowExternalApiException() {
        // Given
        String cityName = "London";
        
        when(restTemplate.getForObject(anyString(), eq(OpenWeatherCurrentResponse.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.TOO_MANY_REQUESTS));
        
        // When & Then
        ExternalApiException exception = assertThrows(ExternalApiException.class, 
                () -> client.fetchCurrentWeather(cityName));
        assertTrue(exception.getMessage().contains("Rate limit exceeded"));
    }
    
    @Test
    void fetchCurrentWeather_WithNetworkError_ShouldThrowExternalApiException() {
        // Given
        String cityName = "London";
        
        when(restTemplate.getForObject(anyString(), eq(OpenWeatherCurrentResponse.class)))
                .thenThrow(new RestClientException("Connection timeout"));
        
        // When & Then
        ExternalApiException exception = assertThrows(ExternalApiException.class, 
                () -> client.fetchCurrentWeather(cityName));
        assertTrue(exception.getMessage().contains("Failed to connect to weather service"));
    }
    
    @Test
    void fetchCurrentWeather_WithNullResponse_ShouldThrowExternalApiException() {
        // Given
        String cityName = "London";
        
        when(restTemplate.getForObject(anyString(), eq(OpenWeatherCurrentResponse.class)))
                .thenReturn(null);
        
        // When & Then
        ExternalApiException exception = assertThrows(ExternalApiException.class, 
                () -> client.fetchCurrentWeather(cityName));
        assertTrue(exception.getMessage().contains("Empty response"));
    }
    
    @Test
    void fetchForecast_WithValidCity_ShouldReturnForecastData() {
        // Given
        String cityName = "London";
        OpenWeatherForecastResponse mockResponse = createMockForecastResponse();
        
        when(restTemplate.getForObject(anyString(), eq(OpenWeatherForecastResponse.class)))
                .thenReturn(mockResponse);
        
        // When
        OpenWeatherForecastResponse result = client.fetchForecast(cityName);
        
        // Then
        assertNotNull(result);
        assertNotNull(result.getCity());
        assertEquals("London", result.getCity().getName());
    }
    
    @Test
    void fetchForecast_WithInvalidCity_ShouldThrowCityNotFoundException() {
        // Given
        String cityName = "InvalidCity123";
        
        when(restTemplate.getForObject(anyString(), eq(OpenWeatherForecastResponse.class)))
                .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));
        
        // When & Then
        assertThrows(CityNotFoundException.class, () -> client.fetchForecast(cityName));
    }
    
    @Test
    void fetchForecast_WithNetworkError_ShouldThrowExternalApiException() {
        // Given
        String cityName = "London";
        
        when(restTemplate.getForObject(anyString(), eq(OpenWeatherForecastResponse.class)))
                .thenThrow(new RestClientException("Connection timeout"));
        
        // When & Then
        ExternalApiException exception = assertThrows(ExternalApiException.class, 
                () -> client.fetchForecast(cityName));
        assertTrue(exception.getMessage().contains("Failed to connect to weather service"));
    }
    
    private OpenWeatherCurrentResponse createMockCurrentResponse() {
        OpenWeatherCurrentResponse response = new OpenWeatherCurrentResponse();
        response.setName("London");
        response.setDt(1700000000L);
        
        OpenWeatherCurrentResponse.Sys sys = new OpenWeatherCurrentResponse.Sys();
        sys.setCountry("GB");
        sys.setSunrise(1699999000L);
        sys.setSunset(1700040000L);
        response.setSys(sys);
        
        OpenWeatherCurrentResponse.Main main = new OpenWeatherCurrentResponse.Main();
        main.setTemp(15.0);
        main.setFeels_like(14.0);
        main.setTemp_min(13.0);
        main.setTemp_max(17.0);
        main.setHumidity(70);
        main.setPressure(1013);
        response.setMain(main);
        
        OpenWeatherCurrentResponse.Wind wind = new OpenWeatherCurrentResponse.Wind();
        wind.setSpeed(5.5);
        wind.setDeg(180);
        response.setWind(wind);
        
        OpenWeatherCurrentResponse.Weather weather = new OpenWeatherCurrentResponse.Weather();
        weather.setMain("Clear");
        weather.setDescription("clear sky");
        weather.setIcon("01d");
        response.setWeather(List.of(weather));
        
        return response;
    }
    
    private OpenWeatherForecastResponse createMockForecastResponse() {
        OpenWeatherForecastResponse response = new OpenWeatherForecastResponse();
        
        OpenWeatherForecastResponse.City city = new OpenWeatherForecastResponse.City();
        city.setName("London");
        city.setCountry("GB");
        response.setCity(city);
        
        response.setList(List.of());
        
        return response;
    }
}
