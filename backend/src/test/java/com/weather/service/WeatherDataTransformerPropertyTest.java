package com.weather.service;

import com.weather.dto.DailyForecast;
import com.weather.dto.ForecastResponse;
import com.weather.dto.WeatherResponse;
import com.weather.dto.openweather.OpenWeatherCurrentResponse;
import com.weather.dto.openweather.OpenWeatherForecastResponse;
import net.jqwik.api.*;
import org.junit.jupiter.api.BeforeEach;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Feature: weather-site, Property 3: Weather data transformation preserves essential information
 * Validates: Requirements 1.3
 */
class WeatherDataTransformerPropertyTest {
    
    private WeatherDataTransformer transformer;
    
    @BeforeEach
    void setUp() {
        transformer = new WeatherDataTransformer();
    }
    
    @Property(tries = 100)
    void transformCurrentWeather_PreservesEssentialFields(
            @ForAll("validCurrentWeatherResponse") OpenWeatherCurrentResponse response) {
        
        // When
        WeatherResponse result = transformer.transformCurrentWeather(response);
        
        // Then - verify essential fields are preserved
        assertNotNull(result, "Transformed response should not be null");
        assertEquals(response.getName(), result.getCityName(), "City name should be preserved");
        
        if (response.getSys() != null) {
            assertEquals(response.getSys().getCountry(), result.getCountry(), "Country should be preserved");
            assertEquals(response.getSys().getSunrise(), result.getSunrise(), "Sunrise should be preserved");
            assertEquals(response.getSys().getSunset(), result.getSunset(), "Sunset should be preserved");
        }
        
        if (response.getMain() != null) {
            assertEquals(response.getMain().getTemp(), result.getTemperature(), "Temperature should be preserved");
            assertEquals(response.getMain().getFeels_like(), result.getFeelsLike(), "Feels like should be preserved");
            assertEquals(response.getMain().getHumidity(), result.getHumidity(), "Humidity should be preserved");
            assertEquals(response.getMain().getPressure(), result.getPressure(), "Pressure should be preserved");
            
            // Verify Fahrenheit conversion
            if (result.getTemperature() != null) {
                assertNotNull(result.getTemperatureFahrenheit(), "Fahrenheit temperature should be calculated");
            }
        }
        
        if (response.getWind() != null) {
            assertEquals(response.getWind().getSpeed(), result.getWindSpeed(), "Wind speed should be preserved");
            assertEquals(response.getWind().getDeg(), result.getWindDirection(), "Wind direction should be preserved");
        }
        
        if (response.getWeather() != null && !response.getWeather().isEmpty()) {
            assertEquals(response.getWeather().get(0).getMain(), result.getWeatherCondition(), 
                    "Weather condition should be preserved");
            assertEquals(response.getWeather().get(0).getDescription(), result.getWeatherDescription(), 
                    "Weather description should be preserved");
            assertEquals(response.getWeather().get(0).getIcon(), result.getWeatherIcon(), 
                    "Weather icon should be preserved");
        }
        
        assertEquals(response.getDt(), result.getTimestamp(), "Timestamp should be preserved");
    }
    
    @Property(tries = 100)
    void transformForecast_PreservesEssentialFields(
            @ForAll("validForecastResponse") OpenWeatherForecastResponse response) {
        
        // When
        ForecastResponse result = transformer.transformForecast(response);
        
        // Then - verify essential fields are preserved
        assertNotNull(result, "Transformed forecast should not be null");
        
        if (response.getCity() != null) {
            assertEquals(response.getCity().getName(), result.getCityName(), "City name should be preserved");
            assertEquals(response.getCity().getCountry(), result.getCountry(), "Country should be preserved");
        }
        
        assertNotNull(result.getForecasts(), "Forecasts list should not be null");
        assertTrue(result.getForecasts().size() <= 5, "Should have at most 5 daily forecasts");
        
        // Verify each forecast has essential fields
        for (DailyForecast forecast : result.getForecasts()) {
            assertNotNull(forecast.getDate(), "Forecast date should not be null");
            assertNotNull(forecast.getTempMin(), "Min temperature should not be null");
            assertNotNull(forecast.getTempMax(), "Max temperature should not be null");
            assertNotNull(forecast.getTempMinFahrenheit(), "Min temperature in Fahrenheit should not be null");
            assertNotNull(forecast.getTempMaxFahrenheit(), "Max temperature in Fahrenheit should not be null");
        }
    }
    
    @Property(tries = 100)
    void transformCurrentWeather_TemperatureConversionIsCorrect(
            @ForAll("validCurrentWeatherResponse") OpenWeatherCurrentResponse response) {
        
        // When
        WeatherResponse result = transformer.transformCurrentWeather(response);
        
        // Then - verify temperature conversion
        if (result.getTemperature() != null && result.getTemperatureFahrenheit() != null) {
            double expectedFahrenheit = (result.getTemperature() * 9.0 / 5.0) + 32.0;
            assertEquals(expectedFahrenheit, result.getTemperatureFahrenheit(), 0.01, 
                    "Fahrenheit conversion should be correct");
        }
        
        if (result.getFeelsLike() != null && result.getFeelsLikeFahrenheit() != null) {
            double expectedFahrenheit = (result.getFeelsLike() * 9.0 / 5.0) + 32.0;
            assertEquals(expectedFahrenheit, result.getFeelsLikeFahrenheit(), 0.01, 
                    "Feels like Fahrenheit conversion should be correct");
        }
    }
    
    @Provide
    Arbitrary<OpenWeatherCurrentResponse> validCurrentWeatherResponse() {
        return Combinators.combine(
                Arbitraries.strings().alpha().ofMinLength(3).ofMaxLength(20),
                Arbitraries.strings().alpha().ofLength(2),
                Arbitraries.doubles().between(-50.0, 50.0),
                Arbitraries.doubles().between(-50.0, 50.0),
                Arbitraries.integers().between(0, 100),
                Arbitraries.integers().between(900, 1100),
                Arbitraries.doubles().between(0.0, 30.0),
                Arbitraries.integers().between(0, 360),
                Arbitraries.strings().alpha().ofMinLength(3).ofMaxLength(15),
                Arbitraries.longs().between(1000000000L, 2000000000L)
        ).as((cityName, country, temp, feelsLike, humidity, pressure, windSpeed, windDir, weatherMain, timestamp) -> {
            OpenWeatherCurrentResponse response = new OpenWeatherCurrentResponse();
            response.setName(cityName);
            response.setDt(timestamp);
            
            OpenWeatherCurrentResponse.Sys sys = new OpenWeatherCurrentResponse.Sys();
            sys.setCountry(country);
            sys.setSunrise(timestamp - 3600);
            sys.setSunset(timestamp + 3600);
            response.setSys(sys);
            
            OpenWeatherCurrentResponse.Main main = new OpenWeatherCurrentResponse.Main();
            main.setTemp(temp);
            main.setFeels_like(feelsLike);
            main.setTemp_min(temp - 2.0);
            main.setTemp_max(temp + 2.0);
            main.setHumidity(humidity);
            main.setPressure(pressure);
            response.setMain(main);
            
            OpenWeatherCurrentResponse.Wind wind = new OpenWeatherCurrentResponse.Wind();
            wind.setSpeed(windSpeed);
            wind.setDeg(windDir);
            response.setWind(wind);
            
            OpenWeatherCurrentResponse.Weather weather = new OpenWeatherCurrentResponse.Weather();
            weather.setMain(weatherMain);
            weather.setDescription(weatherMain.toLowerCase() + " description");
            weather.setIcon("01d");
            response.setWeather(List.of(weather));
            
            return response;
        });
    }
    
    @Provide
    Arbitrary<OpenWeatherForecastResponse> validForecastResponse() {
        return Combinators.combine(
                Arbitraries.strings().alpha().ofMinLength(3).ofMaxLength(20),
                Arbitraries.strings().alpha().ofLength(2),
                Arbitraries.integers().between(8, 40) // Number of forecast items (1-5 days, 8 items per day)
        ).as((cityName, country, itemCount) -> {
            OpenWeatherForecastResponse response = new OpenWeatherForecastResponse();
            
            OpenWeatherForecastResponse.City city = new OpenWeatherForecastResponse.City();
            city.setName(cityName);
            city.setCountry(country);
            response.setCity(city);
            
            List<OpenWeatherForecastResponse.ForecastItem> items = new ArrayList<>();
            long baseTimestamp = 1700000000L;
            
            for (int i = 0; i < itemCount; i++) {
                OpenWeatherForecastResponse.ForecastItem item = new OpenWeatherForecastResponse.ForecastItem();
                item.setDt(baseTimestamp + (i * 10800)); // 3-hour intervals
                item.setDt_txt("2024-01-01 " + String.format("%02d:00:00", (i * 3) % 24));
                
                OpenWeatherForecastResponse.Main main = new OpenWeatherForecastResponse.Main();
                main.setTemp(15.0 + (i % 10));
                main.setTemp_min(12.0 + (i % 10));
                main.setTemp_max(18.0 + (i % 10));
                main.setHumidity(60 + (i % 20));
                item.setMain(main);
                
                OpenWeatherForecastResponse.Weather weather = new OpenWeatherForecastResponse.Weather();
                weather.setMain("Clear");
                weather.setDescription("clear sky");
                weather.setIcon("01d");
                item.setWeather(List.of(weather));
                
                OpenWeatherForecastResponse.Wind wind = new OpenWeatherForecastResponse.Wind();
                wind.setSpeed(5.0 + (i % 5));
                item.setWind(wind);
                
                items.add(item);
            }
            
            response.setList(items);
            return response;
        });
    }
}
