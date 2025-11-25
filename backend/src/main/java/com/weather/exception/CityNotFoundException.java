package com.weather.exception;

public class CityNotFoundException extends WeatherApplicationException {
    public CityNotFoundException(String cityName) {
        super("City not found: " + cityName);
    }
}
