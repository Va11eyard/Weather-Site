package com.weather.exception;

public class InvalidInputException extends WeatherApplicationException {
    public InvalidInputException(String message) {
        super(message);
    }
}
