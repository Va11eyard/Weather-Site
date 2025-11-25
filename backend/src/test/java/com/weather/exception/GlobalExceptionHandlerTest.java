package com.weather.exception;

import com.weather.dto.ErrorResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {
    
    private GlobalExceptionHandler exceptionHandler;
    private WebRequest webRequest;
    
    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/weather/current");
        webRequest = new ServletWebRequest(request);
    }
    
    @Test
    void handleInvalidInputException_ShouldReturnBadRequest() {
        // Given
        InvalidInputException exception = new InvalidInputException("City name cannot be empty");
        
        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleInvalidInputException(exception, webRequest);
        
        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals(400, errorResponse.getStatus());
        assertEquals("Bad Request", errorResponse.getError());
        assertEquals("City name cannot be empty", errorResponse.getMessage());
        assertTrue(errorResponse.getPath().contains("/api/weather/current"));
        assertNotNull(errorResponse.getTimestamp());
    }
    
    @Test
    void handleCityNotFoundException_ShouldReturnNotFound() {
        // Given
        CityNotFoundException exception = new CityNotFoundException("InvalidCity");
        
        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleCityNotFoundException(exception, webRequest);
        
        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals(404, errorResponse.getStatus());
        assertEquals("Not Found", errorResponse.getError());
        assertTrue(errorResponse.getMessage().contains("City not found"));
        assertNotNull(errorResponse.getTimestamp());
    }
    
    @Test
    void handleExternalApiException_ShouldReturnBadGateway() {
        // Given
        ExternalApiException exception = new ExternalApiException("OpenWeatherMap API is down");
        
        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleExternalApiException(exception, webRequest);
        
        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
        
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals(502, errorResponse.getStatus());
        assertEquals("Bad Gateway", errorResponse.getError());
        assertEquals("Weather service temporarily unavailable. Please try again later.", errorResponse.getMessage());
        assertNotNull(errorResponse.getTimestamp());
    }
    
    @Test
    void handleGlobalException_ShouldReturnInternalServerError() {
        // Given
        Exception exception = new RuntimeException("Unexpected error");
        
        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleGlobalException(exception, webRequest);
        
        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals(500, errorResponse.getStatus());
        assertEquals("Internal Server Error", errorResponse.getError());
        assertEquals("An unexpected error occurred. Please try again later.", errorResponse.getMessage());
        assertNotNull(errorResponse.getTimestamp());
    }
    
    @Test
    void errorResponse_ShouldHaveCorrectFormat() {
        // Given
        InvalidInputException exception = new InvalidInputException("Test error");
        
        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleInvalidInputException(exception, webRequest);
        ErrorResponse errorResponse = response.getBody();
        
        // Then
        assertNotNull(errorResponse);
        assertNotNull(errorResponse.getTimestamp());
        assertNotNull(errorResponse.getStatus());
        assertNotNull(errorResponse.getError());
        assertNotNull(errorResponse.getMessage());
        assertNotNull(errorResponse.getPath());
    }
}
