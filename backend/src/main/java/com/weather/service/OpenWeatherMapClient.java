package com.weather.service;

import com.weather.dto.openweather.OpenWeatherCurrentResponse;
import com.weather.dto.openweather.OpenWeatherForecastResponse;
import com.weather.exception.CityNotFoundException;
import com.weather.exception.ExternalApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class OpenWeatherMapClient {
    
    private static final Logger logger = LoggerFactory.getLogger(OpenWeatherMapClient.class);
    
    private final RestTemplate restTemplate;
    private final String apiKey;
    private final String baseUrl;
    
    public OpenWeatherMapClient(
            RestTemplate restTemplate,
            @Value("${openweather.api.key}") String apiKey,
            @Value("${openweather.api.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
    }
    
    public OpenWeatherCurrentResponse fetchCurrentWeather(String cityName) {
        String url = buildCurrentWeatherUrl(cityName);
        logger.info("Fetching current weather for city: {}", cityName);
        
        try {
            OpenWeatherCurrentResponse response = restTemplate.getForObject(url, OpenWeatherCurrentResponse.class);
            
            if (response == null) {
                throw new ExternalApiException("Empty response from OpenWeatherMap API");
            }
            
            logger.info("Successfully fetched current weather for city: {}", cityName);
            return response;
            
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                logger.warn("City not found: {}", cityName);
                throw new CityNotFoundException(cityName);
            } else if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                logger.error("Invalid API key");
                throw new ExternalApiException("Invalid API key");
            } else if (e.getStatusCode().value() == 429) {
                logger.error("Rate limit exceeded");
                throw new ExternalApiException("Rate limit exceeded. Please try again later.");
            }
            logger.error("HTTP error fetching weather data: {}", e.getMessage());
            throw new ExternalApiException("Failed to fetch weather data: " + e.getMessage(), e);
            
        } catch (RestClientException e) {
            logger.error("Error fetching weather data: {}", e.getMessage(), e);
            throw new ExternalApiException("Failed to connect to weather service", e);
        }
    }
    
    public OpenWeatherForecastResponse fetchForecast(String cityName) {
        String url = buildForecastUrl(cityName);
        logger.info("Fetching forecast for city: {}", cityName);
        
        try {
            OpenWeatherForecastResponse response = restTemplate.getForObject(url, OpenWeatherForecastResponse.class);
            
            if (response == null) {
                throw new ExternalApiException("Empty response from OpenWeatherMap API");
            }
            
            logger.info("Successfully fetched forecast for city: {}", cityName);
            return response;
            
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                logger.warn("City not found: {}", cityName);
                throw new CityNotFoundException(cityName);
            } else if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                logger.error("Invalid API key");
                throw new ExternalApiException("Invalid API key");
            } else if (e.getStatusCode().value() == 429) {
                logger.error("Rate limit exceeded");
                throw new ExternalApiException("Rate limit exceeded. Please try again later.");
            }
            logger.error("HTTP error fetching forecast data: {}", e.getMessage());
            throw new ExternalApiException("Failed to fetch forecast data: " + e.getMessage(), e);
            
        } catch (RestClientException e) {
            logger.error("Error fetching forecast data: {}", e.getMessage(), e);
            throw new ExternalApiException("Failed to connect to weather service", e);
        }
    }
    
    private String buildCurrentWeatherUrl(String cityName) {
        return UriComponentsBuilder.fromHttpUrl(baseUrl + "/weather")
                .queryParam("q", cityName)
                .queryParam("appid", apiKey)
                .queryParam("units", "metric")
                .toUriString();
    }
    
    private String buildForecastUrl(String cityName) {
        return UriComponentsBuilder.fromHttpUrl(baseUrl + "/forecast")
                .queryParam("q", cityName)
                .queryParam("appid", apiKey)
                .queryParam("units", "metric")
                .toUriString();
    }
}
