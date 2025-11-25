package com.weather.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyForecast {
    private String date;
    private Double tempMin;
    private Double tempMax;
    private Double tempMinFahrenheit;
    private Double tempMaxFahrenheit;
    private String weatherCondition;
    private String weatherDescription;
    private String weatherIcon;
    private Integer humidity;
    private Double windSpeed;
}
