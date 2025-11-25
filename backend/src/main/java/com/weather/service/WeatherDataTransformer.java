package com.weather.service;

import com.weather.dto.DailyForecast;
import com.weather.dto.ForecastResponse;
import com.weather.dto.WeatherResponse;
import com.weather.dto.openweather.OpenWeatherCurrentResponse;
import com.weather.dto.openweather.OpenWeatherForecastResponse;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class WeatherDataTransformer {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public WeatherResponse transformCurrentWeather(OpenWeatherCurrentResponse response) {
        if (response == null) {
            throw new IllegalArgumentException("Response cannot be null");
        }
        
        Double tempCelsius = response.getMain() != null ? response.getMain().getTemp() : null;
        Double feelsLikeCelsius = response.getMain() != null ? response.getMain().getFeels_like() : null;
        
        return WeatherResponse.builder()
                .cityName(response.getName())
                .country(response.getSys() != null ? response.getSys().getCountry() : null)
                .temperature(tempCelsius)
                .temperatureFahrenheit(celsiusToFahrenheit(tempCelsius))
                .feelsLike(feelsLikeCelsius)
                .feelsLikeFahrenheit(celsiusToFahrenheit(feelsLikeCelsius))
                .tempMin(response.getMain() != null ? response.getMain().getTemp_min() : null)
                .tempMax(response.getMain() != null ? response.getMain().getTemp_max() : null)
                .humidity(response.getMain() != null ? response.getMain().getHumidity() : null)
                .pressure(response.getMain() != null ? response.getMain().getPressure() : null)
                .windSpeed(response.getWind() != null ? response.getWind().getSpeed() : null)
                .windDirection(response.getWind() != null ? response.getWind().getDeg() : null)
                .weatherCondition(response.getWeather() != null && !response.getWeather().isEmpty() 
                        ? response.getWeather().get(0).getMain() : null)
                .weatherDescription(response.getWeather() != null && !response.getWeather().isEmpty() 
                        ? response.getWeather().get(0).getDescription() : null)
                .weatherIcon(response.getWeather() != null && !response.getWeather().isEmpty() 
                        ? response.getWeather().get(0).getIcon() : null)
                .sunrise(response.getSys() != null ? response.getSys().getSunrise() : null)
                .sunset(response.getSys() != null ? response.getSys().getSunset() : null)
                .timestamp(response.getDt())
                .build();
    }
    
    public ForecastResponse transformForecast(OpenWeatherForecastResponse response) {
        if (response == null) {
            throw new IllegalArgumentException("Response cannot be null");
        }
        
        List<DailyForecast> dailyForecasts = aggregateForecastByDay(response.getList());
        
        return ForecastResponse.builder()
                .cityName(response.getCity() != null ? response.getCity().getName() : null)
                .country(response.getCity() != null ? response.getCity().getCountry() : null)
                .forecasts(dailyForecasts)
                .build();
    }
    
    private List<DailyForecast> aggregateForecastByDay(List<OpenWeatherForecastResponse.ForecastItem> items) {
        if (items == null || items.isEmpty()) {
            return new ArrayList<>();
        }
        
        // Group forecast items by date
        Map<String, List<OpenWeatherForecastResponse.ForecastItem>> groupedByDate = items.stream()
                .collect(Collectors.groupingBy(item -> {
                    LocalDate date = Instant.ofEpochSecond(item.getDt())
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate();
                    return date.format(DATE_FORMATTER);
                }));
        
        // Create daily forecasts from grouped data
        return groupedByDate.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .limit(5) // Limit to 5 days
                .map(entry -> createDailyForecast(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }
    
    private DailyForecast createDailyForecast(String date, List<OpenWeatherForecastResponse.ForecastItem> items) {
        // Calculate min and max temperatures for the day
        Double tempMin = items.stream()
                .map(item -> item.getMain().getTemp_min())
                .min(Double::compareTo)
                .orElse(null);
        
        Double tempMax = items.stream()
                .map(item -> item.getMain().getTemp_max())
                .max(Double::compareTo)
                .orElse(null);
        
        // Use the midday forecast (around 12:00) for weather condition, or first available
        OpenWeatherForecastResponse.ForecastItem representativeItem = items.stream()
                .filter(item -> item.getDt_txt() != null && item.getDt_txt().contains("12:00:00"))
                .findFirst()
                .orElse(items.get(0));
        
        // Calculate average humidity and wind speed
        Integer avgHumidity = (int) items.stream()
                .mapToInt(item -> item.getMain().getHumidity())
                .average()
                .orElse(0);
        
        Double avgWindSpeed = items.stream()
                .mapToDouble(item -> item.getWind().getSpeed())
                .average()
                .orElse(0.0);
        
        return DailyForecast.builder()
                .date(date)
                .tempMin(tempMin)
                .tempMax(tempMax)
                .tempMinFahrenheit(celsiusToFahrenheit(tempMin))
                .tempMaxFahrenheit(celsiusToFahrenheit(tempMax))
                .weatherCondition(representativeItem.getWeather() != null && !representativeItem.getWeather().isEmpty()
                        ? representativeItem.getWeather().get(0).getMain() : null)
                .weatherDescription(representativeItem.getWeather() != null && !representativeItem.getWeather().isEmpty()
                        ? representativeItem.getWeather().get(0).getDescription() : null)
                .weatherIcon(representativeItem.getWeather() != null && !representativeItem.getWeather().isEmpty()
                        ? representativeItem.getWeather().get(0).getIcon() : null)
                .humidity(avgHumidity)
                .windSpeed(avgWindSpeed)
                .build();
    }
    
    private Double celsiusToFahrenheit(Double celsius) {
        if (celsius == null) {
            return null;
        }
        return (celsius * 9.0 / 5.0) + 32.0;
    }
}
