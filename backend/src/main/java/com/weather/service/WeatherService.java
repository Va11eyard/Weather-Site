package com.weather.service;

import com.weather.dto.ForecastResponse;
import com.weather.dto.WeatherResponse;
import com.weather.dto.openweather.OpenWeatherCurrentResponse;
import com.weather.dto.openweather.OpenWeatherForecastResponse;
import com.weather.exception.InvalidInputException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class WeatherService {
    
    private static final Logger logger = LoggerFactory.getLogger(WeatherService.class);
    
    private final OpenWeatherMapClient openWeatherMapClient;
    private final WeatherDataTransformer weatherDataTransformer;
    
    public WeatherService(OpenWeatherMapClient openWeatherMapClient, 
                         WeatherDataTransformer weatherDataTransformer) {
        this.openWeatherMapClient = openWeatherMapClient;
        this.weatherDataTransformer = weatherDataTransformer;
    }
    
    public WeatherResponse getCurrentWeather(String cityName) {
        logger.info("Getting current weather for city: {}", cityName);
        
        // Validate input
        validateCityName(cityName);
        
        // Trim and normalize city name
        String normalizedCityName = cityName.trim();
        
        // Fetch data from OpenWeatherMap API
        OpenWeatherCurrentResponse apiResponse = openWeatherMapClient.fetchCurrentWeather(normalizedCityName);
        
        // Transform to our internal format
        WeatherResponse response = weatherDataTransformer.transformCurrentWeather(apiResponse);
        
        logger.info("Successfully retrieved current weather for city: {}", normalizedCityName);
        return response;
    }
    
    public ForecastResponse getForecast(String cityName) {
        logger.info("Getting forecast for city: {}", cityName);
        
        // Validate input
        validateCityName(cityName);
        
        // Trim and normalize city name
        String normalizedCityName = cityName.trim();
        
        // Fetch data from OpenWeatherMap API
        OpenWeatherForecastResponse apiResponse = openWeatherMapClient.fetchForecast(normalizedCityName);
        
        // Transform to our internal format
        ForecastResponse response = weatherDataTransformer.transformForecast(apiResponse);
        
        logger.info("Successfully retrieved forecast for city: {}", normalizedCityName);
        return response;
    }
    
    private void validateCityName(String cityName) {
        if (cityName == null || cityName.trim().isEmpty()) {
            logger.warn("Invalid city name provided: {}", cityName);
            throw new InvalidInputException("City name cannot be empty");
        }
    }
}
