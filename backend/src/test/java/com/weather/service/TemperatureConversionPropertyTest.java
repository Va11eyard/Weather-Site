package com.weather.service;

import com.weather.dto.WeatherResponse;
import com.weather.dto.openweather.OpenWeatherCurrentResponse;
import net.jqwik.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Feature: weather-site, Property 5: Temperature display includes both units
 * Validates: Requirements 2.1
 */
class TemperatureConversionPropertyTest {
    
    private final WeatherDataTransformer transformer = new WeatherDataTransformer();
    
    @Property(tries = 100)
    void transformCurrentWeather_ShouldIncludeBothCelsiusAndFahrenheit(
            @ForAll @DoubleRange(min = -50.0, max = 50.0) double tempCelsius,
            @ForAll @DoubleRange(min = -50.0, max = 50.0) double feelsLikeCelsius) {
        
        // Given
        OpenWeatherCurrentResponse response = createResponseWithTemperature(tempCelsius, feelsLikeCelsius);
        
        // When
        WeatherResponse result = transformer.transformCurrentWeather(response);
        
        // Then
        assertNotNull(result.getTemperature(), "Celsius temperature should be present");
        assertNotNull(result.getTemperatureFahrenheit(), "Fahrenheit temperature should be present");
        assertNotNull(result.getFeelsLike(), "Celsius feels-like temperature should be present");
        assertNotNull(result.getFeelsLikeFahrenheit(), "Fahrenheit feels-like temperature should be present");
        
        assertEquals(tempCelsius, result.getTemperature(), 0.01, 
                "Celsius temperature should match input");
        assertEquals(feelsLikeCelsius, result.getFeelsLike(), 0.01, 
                "Celsius feels-like temperature should match input");
    }
    
    @Property(tries = 100)
    void temperatureConversion_ShouldBeAccurate(
            @ForAll @DoubleRange(min = -50.0, max = 50.0) double tempCelsius) {
        
        // Given
        OpenWeatherCurrentResponse response = createResponseWithTemperature(tempCelsius, tempCelsius);
        
        // When
        WeatherResponse result = transformer.transformCurrentWeather(response);
        
        // Then
        double expectedFahrenheit = (tempCelsius * 9.0 / 5.0) + 32.0;
        assertEquals(expectedFahrenheit, result.getTemperatureFahrenheit(), 0.01,
                "Fahrenheit conversion should be accurate: F = (C * 9/5) + 32");
    }
    
    @Property(tries = 100)
    void feelsLikeConversion_ShouldBeAccurate(
            @ForAll @DoubleRange(min = -50.0, max = 50.0) double feelsLikeCelsius) {
        
        // Given
        OpenWeatherCurrentResponse response = createResponseWithTemperature(20.0, feelsLikeCelsius);
        
        // When
        WeatherResponse result = transformer.transformCurrentWeather(response);
        
        // Then
        double expectedFahrenheit = (feelsLikeCelsius * 9.0 / 5.0) + 32.0;
        assertEquals(expectedFahrenheit, result.getFeelsLikeFahrenheit(), 0.01,
                "Feels-like Fahrenheit conversion should be accurate");
    }
    
    @Property(tries = 100)
    void temperatureConversion_ShouldBeReversible(
            @ForAll @DoubleRange(min = -50.0, max = 50.0) double tempCelsius) {
        
        // Given
        OpenWeatherCurrentResponse response = createResponseWithTemperature(tempCelsius, tempCelsius);
        
        // When
        WeatherResponse result = transformer.transformCurrentWeather(response);
        
        // Then - convert back from Fahrenheit to Celsius
        double convertedBackToCelsius = (result.getTemperatureFahrenheit() - 32.0) * 5.0 / 9.0;
        assertEquals(tempCelsius, convertedBackToCelsius, 0.01,
                "Temperature conversion should be reversible");
    }
    
    @Property(tries = 100)
    void temperatureConversion_KnownValues_ShouldBeCorrect(
            @ForAll("knownTemperatureConversions") TemperatureConversion conversion) {
        
        // Given
        OpenWeatherCurrentResponse response = createResponseWithTemperature(
                conversion.celsius, conversion.celsius);
        
        // When
        WeatherResponse result = transformer.transformCurrentWeather(response);
        
        // Then
        assertEquals(conversion.fahrenheit, result.getTemperatureFahrenheit(), 0.1,
                String.format("%s°C should convert to %s°F", conversion.celsius, conversion.fahrenheit));
    }
    
    @Property(tries = 100)
    void bothUnits_ShouldAlwaysBePresent_WhenTemperatureExists(
            @ForAll @DoubleRange(min = -273.15, max = 100.0) double tempCelsius) {
        
        // Given
        OpenWeatherCurrentResponse response = createResponseWithTemperature(tempCelsius, tempCelsius);
        
        // When
        WeatherResponse result = transformer.transformCurrentWeather(response);
        
        // Then
        if (result.getTemperature() != null) {
            assertNotNull(result.getTemperatureFahrenheit(),
                    "If Celsius temperature exists, Fahrenheit must also exist");
        }
        
        if (result.getFeelsLike() != null) {
            assertNotNull(result.getFeelsLikeFahrenheit(),
                    "If Celsius feels-like exists, Fahrenheit must also exist");
        }
    }
    
    @Provide
    Arbitrary<TemperatureConversion> knownTemperatureConversions() {
        return Arbitraries.of(
                new TemperatureConversion(0.0, 32.0),      // Freezing point
                new TemperatureConversion(100.0, 212.0),   // Boiling point
                new TemperatureConversion(-40.0, -40.0),   // Same in both scales
                new TemperatureConversion(20.0, 68.0),     // Room temperature
                new TemperatureConversion(37.0, 98.6),     // Body temperature
                new TemperatureConversion(-17.8, 0.0),     // Zero Fahrenheit
                new TemperatureConversion(25.0, 77.0),     // Warm day
                new TemperatureConversion(-10.0, 14.0)     // Cold day
        );
    }
    
    private OpenWeatherCurrentResponse createResponseWithTemperature(double temp, double feelsLike) {
        OpenWeatherCurrentResponse response = new OpenWeatherCurrentResponse();
        response.setName("TestCity");
        response.setDt(1700000000L);
        
        OpenWeatherCurrentResponse.Sys sys = new OpenWeatherCurrentResponse.Sys();
        sys.setCountry("US");
        sys.setSunrise(1699999000L);
        sys.setSunset(1700040000L);
        response.setSys(sys);
        
        OpenWeatherCurrentResponse.Main main = new OpenWeatherCurrentResponse.Main();
        main.setTemp(temp);
        main.setFeels_like(feelsLike);
        main.setTemp_min(temp - 2.0);
        main.setTemp_max(temp + 2.0);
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
    
    private static class TemperatureConversion {
        final double celsius;
        final double fahrenheit;
        
        TemperatureConversion(double celsius, double fahrenheit) {
            this.celsius = celsius;
            this.fahrenheit = fahrenheit;
        }
    }
}
