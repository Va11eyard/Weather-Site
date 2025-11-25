package com.weather.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeatherResponse {
    private String cityName;
    private String country;
    private Double temperature;
    private Double temperatureFahrenheit;
    private Double feelsLike;
    private Double feelsLikeFahrenheit;
    private Double tempMin;
    private Double tempMax;
    private Integer humidity;
    private Integer pressure;
    private Double windSpeed;
    private Integer windDirection;
    private String weatherCondition;
    private String weatherDescription;
    private String weatherIcon;
    private Long sunrise;
    private Long sunset;
    private Long timestamp;
}
