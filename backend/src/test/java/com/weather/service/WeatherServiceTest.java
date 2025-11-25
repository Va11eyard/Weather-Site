package com.weather.service;

import com.weather.dto.ForecastResponse;
import com.weather.dto.WeatherResponse;
import com.weather.dto.openweather.OpenWeatherCurrentResponse;
import com.weather.dto.openweather.OpenWeatherForecastResponse;
import com.weather.exception.CityNotFoundException;
import com.weather.exception.InvalidInputException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WeatherServiceTest {
    
    @Mock
    private OpenWeatherMapClient openWeatherMapClient;
    
    @Mock
    private WeatherDataTransformer weatherDataTransformer;
    
    private WeatherService weatherService;
    
    @BeforeEach
    void setUp() {
        weatherService = new WeatherService(openWeatherMapClient, weatherDataTransformer);
    }
    
    @Test
    void getCurrentWeather_WithValidCity_ShouldReturnWeatherData() {
        // Given
        String cityName = "London";
        OpenWeatherCurrentResponse apiResponse = createMockCurrentResponse();
        WeatherResponse expectedResponse = createMockWeatherResponse();
        
        when(openWeatherMapClient.fetchCurrentWeather(cityName)).thenReturn(apiResponse);
        when(weatherDataTransformer.transformCurrentWeather(apiResponse)).thenReturn(expectedResponse);
        
        // When
        WeatherResponse result = weatherService.getCurrentWeather(cityName);
        
        // Then
        assertNotNull(result);
        assertEquals(expectedResponse, result);
        verify(openWeatherMapClient).fetchCurrentWeather(cityName);
        verify(weatherDataTransformer).transformCurrentWeather(apiResponse);
    }
    
    @Test
    void getCurrentWeather_WithEmptyString_ShouldThrowInvalidInputException() {
        // When & Then
        assertThrows(InvalidInputException.class, 
                () -> weatherService.getCurrentWeather(""));
        
        verify(openWeatherMapClient, never()).fetchCurrentWeather(anyString());
    }
    
    @Test
    void getCurrentWeather_WithWhitespaceOnly_ShouldThrowInvalidInputException() {
        // When & Then
        assertThrows(InvalidInputException.class, 
                () -> weatherService.getCurrentWeather("   "));
        
        verify(openWeatherMapClient, never()).fetchCurrentWeather(anyString());
    }
    
    @Test
    void getCurrentWeather_WithNull_ShouldThrowInvalidInputException() {
        // When & Then
        assertThrows(InvalidInputException.class, 
                () -> weatherService.getCurrentWeather(null));
        
        verify(openWeatherMapClient, never()).fetchCurrentWeather(anyString());
    }
    
    @Test
    void getCurrentWeather_WithLeadingAndTrailingWhitespace_ShouldTrimAndProcess() {
        // Given
        String cityNameWithWhitespace = "  London  ";
        String trimmedCityName = "London";
        OpenWeatherCurrentResponse apiResponse = createMockCurrentResponse();
        WeatherResponse expectedResponse = createMockWeatherResponse();
        
        when(openWeatherMapClient.fetchCurrentWeather(trimmedCityName)).thenReturn(apiResponse);
        when(weatherDataTransformer.transformCurrentWeather(apiResponse)).thenReturn(expectedResponse);
        
        // When
        WeatherResponse result = weatherService.getCurrentWeather(cityNameWithWhitespace);
        
        // Then
        assertNotNull(result);
        verify(openWeatherMapClient).fetchCurrentWeather(trimmedCityName);
    }
    
    @Test
    void getCurrentWeather_WithInvalidCity_ShouldPropagateException() {
        // Given
        String cityName = "InvalidCity123";
        
        when(openWeatherMapClient.fetchCurrentWeather(cityName))
                .thenThrow(new CityNotFoundException(cityName));
        
        // When & Then
        assertThrows(CityNotFoundException.class, 
                () -> weatherService.getCurrentWeather(cityName));
    }
    
    @Test
    void getForecast_WithValidCity_ShouldReturnForecastData() {
        // Given
        String cityName = "London";
        OpenWeatherForecastResponse apiResponse = createMockForecastResponse();
        ForecastResponse expectedResponse = createMockForecastResponseDto();
        
        when(openWeatherMapClient.fetchForecast(cityName)).thenReturn(apiResponse);
        when(weatherDataTransformer.transformForecast(apiResponse)).thenReturn(expectedResponse);
        
        // When
        ForecastResponse result = weatherService.getForecast(cityName);
        
        // Then
        assertNotNull(result);
        assertEquals(expectedResponse, result);
        verify(openWeatherMapClient).fetchForecast(cityName);
        verify(weatherDataTransformer).transformForecast(apiResponse);
    }
    
    @Test
    void getForecast_WithEmptyString_ShouldThrowInvalidInputException() {
        // When & Then
        assertThrows(InvalidInputException.class, 
                () -> weatherService.getForecast(""));
        
        verify(openWeatherMapClient, never()).fetchForecast(anyString());
    }
    
    @Test
    void getForecast_WithWhitespaceOnly_ShouldThrowInvalidInputException() {
        // When & Then
        assertThrows(InvalidInputException.class, 
                () -> weatherService.getForecast("   "));
        
        verify(openWeatherMapClient, never()).fetchForecast(anyString());
    }
    
    @Test
    void getForecast_WithNull_ShouldThrowInvalidInputException() {
        // When & Then
        assertThrows(InvalidInputException.class, 
                () -> weatherService.getForecast(null));
        
        verify(openWeatherMapClient, never()).fetchForecast(anyString());
    }
    
    @Test
    void getForecast_WithInvalidCity_ShouldPropagateException() {
        // Given
        String cityName = "InvalidCity123";
        
        when(openWeatherMapClient.fetchForecast(cityName))
                .thenThrow(new CityNotFoundException(cityName));
        
        // When & Then
        assertThrows(CityNotFoundException.class, 
                () -> weatherService.getForecast(cityName));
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
    
    private WeatherResponse createMockWeatherResponse() {
        return WeatherResponse.builder()
                .cityName("London")
                .country("GB")
                .temperature(15.0)
                .temperatureFahrenheit(59.0)
                .feelsLike(14.0)
                .feelsLikeFahrenheit(57.2)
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
    
    private OpenWeatherForecastResponse createMockForecastResponse() {
        OpenWeatherForecastResponse response = new OpenWeatherForecastResponse();
        
        OpenWeatherForecastResponse.City city = new OpenWeatherForecastResponse.City();
        city.setName("London");
        city.setCountry("GB");
        response.setCity(city);
        
        response.setList(new ArrayList<>());
        
        return response;
    }
    
    private ForecastResponse createMockForecastResponseDto() {
        return ForecastResponse.builder()
                .cityName("London")
                .country("GB")
                .forecasts(new ArrayList<>())
                .build();
    }
}
