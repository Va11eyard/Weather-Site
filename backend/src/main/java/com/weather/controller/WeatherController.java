package com.weather.controller;

import com.weather.dto.ForecastResponse;
import com.weather.dto.WeatherResponse;
import com.weather.service.WeatherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {
    
    private static final Logger logger = LoggerFactory.getLogger(WeatherController.class);
    
    private final WeatherService weatherService;
    
    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }
    
    @GetMapping("/current")
    public ResponseEntity<WeatherResponse> getCurrentWeather(@RequestParam String city) {
        logger.info("Received request for current weather: city={}", city);
        
        WeatherResponse response = weatherService.getCurrentWeather(city);
        
        logger.info("Successfully processed current weather request for city: {}", city);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/forecast")
    public ResponseEntity<ForecastResponse> getForecast(@RequestParam String city) {
        logger.info("Received request for forecast: city={}", city);
        
        ForecastResponse response = weatherService.getForecast(city);
        
        logger.info("Successfully processed forecast request for city: {}", city);
        return ResponseEntity.ok(response);
    }
}
