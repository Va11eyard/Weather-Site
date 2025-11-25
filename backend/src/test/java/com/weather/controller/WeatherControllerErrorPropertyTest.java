package com.weather.controller;

import com.weather.dto.ErrorResponse;
import com.weather.exception.CityNotFoundException;
import com.weather.exception.ExternalApiException;
import com.weather.exception.InvalidInputException;
import com.weather.service.WeatherService;
import net.jqwik.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import com.weather.exception.GlobalExceptionHandler;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Feature: weather-site, Property 10: Service errors return proper HTTP status
 * Validates: Requirements 5.1
 */
@ExtendWith(MockitoExtension.class)
class WeatherControllerErrorPropertyTest {
    
    @Mock
    private WeatherService weatherService;
    
    @InjectMocks
    private GlobalExceptionHandler exceptionHandler;
    
    private WebRequest webRequest;
    
    @Property(tries = 100)
    void invalidInputException_ShouldReturn400BadRequest(
            @ForAll("errorMessages") String errorMessage) {
        
        // Given
        setupWebRequest();
        InvalidInputException exception = new InvalidInputException(errorMessage);
        
        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleInvalidInputException(exception, webRequest);
        
        // Then
        assertNotNull(response, "Response should not be null");
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode(), 
                "Invalid input should return 400 Bad Request");
        
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse, "Error response body should not be null");
        assertEquals(400, errorResponse.getStatus(), "Status code should be 400");
        assertEquals("Bad Request", errorResponse.getError(), "Error type should be Bad Request");
        assertEquals(errorMessage, errorResponse.getMessage(), "Error message should be preserved");
        assertNotNull(errorResponse.getTimestamp(), "Timestamp should be present");
        assertNotNull(errorResponse.getPath(), "Path should be present");
    }
    
    @Property(tries = 100)
    void cityNotFoundException_ShouldReturn404NotFound(
            @ForAll("cityNames") String cityName) {
        
        // Given
        setupWebRequest();
        CityNotFoundException exception = new CityNotFoundException(cityName);
        
        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleCityNotFoundException(exception, webRequest);
        
        // Then
        assertNotNull(response, "Response should not be null");
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode(), 
                "City not found should return 404 Not Found");
        
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse, "Error response body should not be null");
        assertEquals(404, errorResponse.getStatus(), "Status code should be 404");
        assertEquals("Not Found", errorResponse.getError(), "Error type should be Not Found");
        assertTrue(errorResponse.getMessage().contains("City not found"), 
                "Error message should indicate city not found");
        assertNotNull(errorResponse.getTimestamp(), "Timestamp should be present");
    }
    
    @Property(tries = 100)
    void externalApiException_ShouldReturn502BadGateway(
            @ForAll("errorMessages") String errorMessage) {
        
        // Given
        setupWebRequest();
        ExternalApiException exception = new ExternalApiException(errorMessage);
        
        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleExternalApiException(exception, webRequest);
        
        // Then
        assertNotNull(response, "Response should not be null");
        assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode(), 
                "External API error should return 502 Bad Gateway");
        
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse, "Error response body should not be null");
        assertEquals(502, errorResponse.getStatus(), "Status code should be 502");
        assertEquals("Bad Gateway", errorResponse.getError(), "Error type should be Bad Gateway");
        assertNotNull(errorResponse.getMessage(), "Error message should be present");
        assertNotNull(errorResponse.getTimestamp(), "Timestamp should be present");
    }
    
    @Property(tries = 100)
    void unexpectedException_ShouldReturn500InternalServerError(
            @ForAll("errorMessages") String errorMessage) {
        
        // Given
        setupWebRequest();
        RuntimeException exception = new RuntimeException(errorMessage);
        
        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleGlobalException(exception, webRequest);
        
        // Then
        assertNotNull(response, "Response should not be null");
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode(), 
                "Unexpected error should return 500 Internal Server Error");
        
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse, "Error response body should not be null");
        assertEquals(500, errorResponse.getStatus(), "Status code should be 500");
        assertEquals("Internal Server Error", errorResponse.getError(), 
                "Error type should be Internal Server Error");
        assertNotNull(errorResponse.getMessage(), "Error message should be present");
        assertNotNull(errorResponse.getTimestamp(), "Timestamp should be present");
    }
    
    @Property(tries = 100)
    void errorResponse_ShouldAlwaysHaveRequiredFields(
            @ForAll("exceptions") Exception exception) {
        
        // Given
        setupWebRequest();
        
        // When
        ResponseEntity<ErrorResponse> response;
        if (exception instanceof InvalidInputException) {
            response = exceptionHandler.handleInvalidInputException((InvalidInputException) exception, webRequest);
        } else if (exception instanceof CityNotFoundException) {
            response = exceptionHandler.handleCityNotFoundException((CityNotFoundException) exception, webRequest);
        } else if (exception instanceof ExternalApiException) {
            response = exceptionHandler.handleExternalApiException((ExternalApiException) exception, webRequest);
        } else {
            response = exceptionHandler.handleGlobalException(exception, webRequest);
        }
        
        // Then
        assertNotNull(response, "Response should not be null");
        assertNotNull(response.getBody(), "Response body should not be null");
        
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse.getTimestamp(), "Timestamp should always be present");
        assertNotNull(errorResponse.getStatus(), "Status should always be present");
        assertNotNull(errorResponse.getError(), "Error type should always be present");
        assertNotNull(errorResponse.getMessage(), "Message should always be present");
        assertNotNull(errorResponse.getPath(), "Path should always be present");
        
        assertTrue(errorResponse.getStatus() >= 400 && errorResponse.getStatus() < 600,
                "Status code should be in error range (4xx or 5xx)");
    }
    
    @Property(tries = 100)
    void errorResponse_StatusCodeShouldMatchHttpStatus(
            @ForAll("exceptions") Exception exception) {
        
        // Given
        setupWebRequest();
        
        // When
        ResponseEntity<ErrorResponse> response;
        if (exception instanceof InvalidInputException) {
            response = exceptionHandler.handleInvalidInputException((InvalidInputException) exception, webRequest);
        } else if (exception instanceof CityNotFoundException) {
            response = exceptionHandler.handleCityNotFoundException((CityNotFoundException) exception, webRequest);
        } else if (exception instanceof ExternalApiException) {
            response = exceptionHandler.handleExternalApiException((ExternalApiException) exception, webRequest);
        } else {
            response = exceptionHandler.handleGlobalException(exception, webRequest);
        }
        
        // Then
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals(response.getStatusCode().value(), errorResponse.getStatus(),
                "HTTP status code should match error response status field");
    }
    
    @Provide
    Arbitrary<String> errorMessages() {
        return Arbitraries.oneOf(
                Arbitraries.strings().alpha().ofMinLength(5).ofMaxLength(100),
                Arbitraries.just("Service unavailable"),
                Arbitraries.just("Connection timeout"),
                Arbitraries.just("Invalid API key"),
                Arbitraries.just("Rate limit exceeded")
        );
    }
    
    @Provide
    Arbitrary<String> cityNames() {
        return Arbitraries.strings().alpha().ofMinLength(3).ofMaxLength(30);
    }
    
    @Provide
    Arbitrary<Exception> exceptions() {
        return Arbitraries.oneOf(
                Arbitraries.strings().alpha().ofMinLength(5).ofMaxLength(50)
                        .map(InvalidInputException::new),
                Arbitraries.strings().alpha().ofMinLength(3).ofMaxLength(30)
                        .map(CityNotFoundException::new),
                Arbitraries.strings().alpha().ofMinLength(5).ofMaxLength(50)
                        .map(ExternalApiException::new),
                Arbitraries.strings().alpha().ofMinLength(5).ofMaxLength(50)
                        .map(RuntimeException::new)
        );
    }
    
    private void setupWebRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/weather/current");
        webRequest = new ServletWebRequest(request);
    }
}
