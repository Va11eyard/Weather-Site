package com.weather.service;

import com.weather.dto.WeatherResponse;
import com.weather.dto.openweather.OpenWeatherCurrentResponse;
import com.weather.exception.InvalidInputException;
import net.jqwik.api.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Feature: weather-site, Property 1: Input validation rejects empty strings
 * Validates: Requirements 1.1
 */
@ExtendWith(MockitoExtension.class)
class WeatherServiceInputValidationPropertyTest {
    
    @Mock
    private OpenWeatherMapClient openWeatherMapClient;
    
    @Mock
    private WeatherDataTransformer weatherDataTransformer;
    
    private WeatherService weatherService;
    
    @BeforeEach
    void setUp() {
        weatherService = new WeatherService(openWeatherMapClient, weatherDataTransformer);
    }
    
    @Property(tries = 100)
    void getCurrentWeather_WithEmptyOrWhitespaceString_ShouldRejectInput(
            @ForAll("emptyOrWhitespaceStrings") String cityName) {
        
        // When & Then
        assertThrows(InvalidInputException.class, 
                () -> weatherService.getCurrentWeather(cityName),
                "Empty or whitespace-only city names should be rejected");
    }
    
    @Property(tries = 100)
    void getForecast_WithEmptyOrWhitespaceString_ShouldRejectInput(
            @ForAll("emptyOrWhitespaceStrings") String cityName) {
        
        // When & Then
        assertThrows(InvalidInputException.class, 
                () -> weatherService.getForecast(cityName),
                "Empty or whitespace-only city names should be rejected");
    }
    
    @Property(tries = 100)
    void getCurrentWeather_WithValidNonEmptyString_ShouldAcceptInput(
            @ForAll("validCityNames") String cityName) {
        
        // Given
        OpenWeatherCurrentResponse mockApiResponse = createMockCurrentResponse();
        WeatherResponse mockTransformedResponse = createMockWeatherResponse();
        
        when(openWeatherMapClient.fetchCurrentWeather(anyString())).thenReturn(mockApiResponse);
        when(weatherDataTransformer.transformCurrentWeather(mockApiResponse)).thenReturn(mockTransformedResponse);
        
        // When
        WeatherResponse result = weatherService.getCurrentWeather(cityName);
        
        // Then
        assertNotNull(result, "Valid city names should be accepted and return a result");
    }
    
    @Property(tries = 100)
    void getCurrentWeather_WithLeadingOrTrailingWhitespace_ShouldTrimAndAccept(
            @ForAll("validCityNames") String cityName,
            @ForAll("whitespaceStrings") String leadingWhitespace,
            @ForAll("whitespaceStrings") String trailingWhitespace) {
        
        // Given
        String cityNameWithWhitespace = leadingWhitespace + cityName + trailingWhitespace;
        OpenWeatherCurrentResponse mockApiResponse = createMockCurrentResponse();
        WeatherResponse mockTransformedResponse = createMockWeatherResponse();
        
        when(openWeatherMapClient.fetchCurrentWeather(anyString())).thenReturn(mockApiResponse);
        when(weatherDataTransformer.transformCurrentWeather(mockApiResponse)).thenReturn(mockTransformedResponse);
        
        // When
        WeatherResponse result = weatherService.getCurrentWeather(cityNameWithWhitespace);
        
        // Then
        assertNotNull(result, "City names with leading/trailing whitespace should be trimmed and accepted");
    }
    
    @Provide
    Arbitrary<String> emptyOrWhitespaceStrings() {
        return Arbitraries.oneOf(
                Arbitraries.just(""),
                Arbitraries.just(" "),
                Arbitraries.just("  "),
                Arbitraries.just("   "),
                Arbitraries.just("\t"),
                Arbitraries.just("\n"),
                Arbitraries.just(" \t \n "),
                Arbitraries.just((String) null),
                Arbitraries.strings().whitespace().ofMinLength(1).ofMaxLength(10)
        );
    }
    
    @Provide
    Arbitrary<String> validCityNames() {
        return Arbitraries.strings()
                .alpha()
                .ofMinLength(1)
                .ofMaxLength(50)
                .filter(s -> !s.trim().isEmpty());
    }
    
    @Provide
    Arbitrary<String> whitespaceStrings() {
        return Arbitraries.oneOf(
                Arbitraries.just(""),
                Arbitraries.just(" "),
                Arbitraries.just("  "),
                Arbitraries.just("\t")
        );
    }
    
    private OpenWeatherCurrentResponse createMockCurrentResponse() {
        OpenWeatherCurrentResponse response = new OpenWeatherCurrentResponse();
        response.setName("TestCity");
        response.setDt(1700000000L);
        
        OpenWeatherCurrentResponse.Sys sys = new OpenWeatherCurrentResponse.Sys();
        sys.setCountry("US");
        sys.setSunrise(1699999000L);
        sys.setSunset(1700040000L);
        response.setSys(sys);
        
        OpenWeatherCurrentResponse.Main main = new OpenWeatherCurrentResponse.Main();
        main.setTemp(20.0);
        main.setFeels_like(19.0);
        main.setTemp_min(18.0);
        main.setTemp_max(22.0);
        main.setHumidity(65);
        main.setPressure(1013);
        response.setMain(main);
        
        OpenWeatherCurrentResponse.Wind wind = new OpenWeatherCurrentResponse.Wind();
        wind.setSpeed(5.0);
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
                .cityName("TestCity")
                .country("US")
                .temperature(20.0)
                .temperatureFahrenheit(68.0)
                .feelsLike(19.0)
                .feelsLikeFahrenheit(66.2)
                .humidity(65)
                .pressure(1013)
                .windSpeed(5.0)
                .windDirection(180)
                .weatherCondition("Clear")
                .weatherDescription("clear sky")
                .weatherIcon("01d")
                .sunrise(1699999000L)
                .sunset(1700040000L)
                .timestamp(1700000000L)
                .build();
    }
}
