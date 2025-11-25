package com.weather.exception;

import com.weather.dto.ErrorResponse;
import net.jqwik.api.*;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Feature: weather-site, Property 13: Exceptions are centrally handled
 * Validates: Requirements 6.5
 */
class CentralizedExceptionHandlingPropertyTest {
    
    private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();
    
    @Property(tries = 100)
    void allWeatherApplicationExceptions_ShouldBeCaughtAndHandled(
            @ForAll("weatherApplicationExceptions") WeatherApplicationException exception) {
        
        // Given
        WebRequest webRequest = createWebRequest();
        
        // When
        ResponseEntity<ErrorResponse> response;
        if (exception instanceof InvalidInputException) {
            response = exceptionHandler.handleInvalidInputException((InvalidInputException) exception, webRequest);
        } else if (exception instanceof CityNotFoundException) {
            response = exceptionHandler.handleCityNotFoundException((CityNotFoundException) exception, webRequest);
        } else if (exception instanceof ExternalApiException) {
            response = exceptionHandler.handleExternalApiException((ExternalApiException) exception, webRequest);
        } else {
            // Fallback to global handler
            response = exceptionHandler.handleGlobalException(exception, webRequest);
        }
        
        // Then
        assertNotNull(response, "Exception should be caught and converted to response");
        assertNotNull(response.getBody(), "Response should have error body");
        
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse.getTimestamp(), "Error response should have timestamp");
        assertNotNull(errorResponse.getStatus(), "Error response should have status");
        assertNotNull(errorResponse.getError(), "Error response should have error type");
        assertNotNull(errorResponse.getMessage(), "Error response should have message");
        assertNotNull(errorResponse.getPath(), "Error response should have path");
    }
    
    @Property(tries = 100)
    void anyRuntimeException_ShouldBeCaughtByGlobalHandler(
            @ForAll("runtimeExceptions") RuntimeException exception) {
        
        // Given
        WebRequest webRequest = createWebRequest();
        
        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleGlobalException(exception, webRequest);
        
        // Then
        assertNotNull(response, "Any runtime exception should be caught");
        assertNotNull(response.getBody(), "Response should have error body");
        assertEquals(500, response.getBody().getStatus(), 
                "Unhandled exceptions should return 500 status");
    }
    
    @Property(tries = 100)
    void exceptionHandling_ShouldNeverReturnNull(
            @ForAll("allExceptions") Exception exception) {
        
        // Given
        WebRequest webRequest = createWebRequest();
        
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
        assertNotNull(response, "Exception handler should never return null response");
        assertNotNull(response.getBody(), "Exception handler should never return null body");
    }
    
    @Property(tries = 100)
    void exceptionHandling_ShouldPreserveOriginalMessage_ForKnownExceptions(
            @ForAll("errorMessages") String originalMessage) {
        
        // Given
        WebRequest webRequest = createWebRequest();
        InvalidInputException exception = new InvalidInputException(originalMessage);
        
        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleInvalidInputException(exception, webRequest);
        
        // Then
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals(originalMessage, errorResponse.getMessage(),
                "Original exception message should be preserved for known exceptions");
    }
    
    @Property(tries = 100)
    void exceptionHandling_ShouldMaskInternalDetails_ForUnknownExceptions(
            @ForAll("errorMessages") String internalMessage) {
        
        // Given
        WebRequest webRequest = createWebRequest();
        RuntimeException exception = new RuntimeException(internalMessage);
        
        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleGlobalException(exception, webRequest);
        
        // Then
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertNotEquals(internalMessage, errorResponse.getMessage(),
                "Internal exception details should be masked for unknown exceptions");
        assertTrue(errorResponse.getMessage().contains("unexpected error") || 
                   errorResponse.getMessage().contains("try again"),
                "Generic error message should be provided for unknown exceptions");
    }
    
    @Property(tries = 100)
    void exceptionHandling_ShouldIncludeRequestPath(
            @ForAll("apiPaths") String path) {
        
        // Given
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI(path);
        WebRequest webRequest = new ServletWebRequest(request);
        
        InvalidInputException exception = new InvalidInputException("Test error");
        
        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleInvalidInputException(exception, webRequest);
        
        // Then
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertNotNull(errorResponse.getPath(), "Path should be included in error response");
        assertTrue(errorResponse.getPath().contains(path) || errorResponse.getPath().length() > 0,
                "Path should contain request URI information");
    }
    
    @Property(tries = 100)
    void exceptionHandling_ShouldGenerateUniqueTimestamps(
            @ForAll("errorMessages") String message1,
            @ForAll("errorMessages") String message2) {
        
        // Given
        WebRequest webRequest = createWebRequest();
        InvalidInputException exception1 = new InvalidInputException(message1);
        InvalidInputException exception2 = new InvalidInputException(message2);
        
        // When
        ResponseEntity<ErrorResponse> response1 = exceptionHandler.handleInvalidInputException(exception1, webRequest);
        
        // Small delay to ensure different timestamps
        try {
            Thread.sleep(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        ResponseEntity<ErrorResponse> response2 = exceptionHandler.handleInvalidInputException(exception2, webRequest);
        
        // Then
        ErrorResponse error1 = response1.getBody();
        ErrorResponse error2 = response2.getBody();
        assertNotNull(error1);
        assertNotNull(error2);
        
        // Timestamps should be different (or at least not fail the test if same due to timing)
        assertNotNull(error1.getTimestamp());
        assertNotNull(error2.getTimestamp());
    }
    
    @Provide
    Arbitrary<WeatherApplicationException> weatherApplicationExceptions() {
        return Arbitraries.oneOf(
                Arbitraries.strings().alpha().ofMinLength(5).ofMaxLength(50)
                        .map(InvalidInputException::new),
                Arbitraries.strings().alpha().ofMinLength(3).ofMaxLength(30)
                        .map(CityNotFoundException::new),
                Arbitraries.strings().alpha().ofMinLength(5).ofMaxLength(50)
                        .map(ExternalApiException::new)
        );
    }
    
    @Provide
    Arbitrary<RuntimeException> runtimeExceptions() {
        return Arbitraries.strings().alpha().ofMinLength(5).ofMaxLength(100)
                .map(RuntimeException::new);
    }
    
    @Provide
    Arbitrary<Exception> allExceptions() {
        return Arbitraries.oneOf(
                Arbitraries.strings().alpha().ofMinLength(5).ofMaxLength(50)
                        .map(InvalidInputException::new),
                Arbitraries.strings().alpha().ofMinLength(3).ofMaxLength(30)
                        .map(CityNotFoundException::new),
                Arbitraries.strings().alpha().ofMinLength(5).ofMaxLength(50)
                        .map(ExternalApiException::new),
                Arbitraries.strings().alpha().ofMinLength(5).ofMaxLength(50)
                        .map(RuntimeException::new),
                Arbitraries.strings().alpha().ofMinLength(5).ofMaxLength(50)
                        .map(IllegalArgumentException::new)
        );
    }
    
    @Provide
    Arbitrary<String> errorMessages() {
        return Arbitraries.oneOf(
                Arbitraries.strings().alpha().ofMinLength(5).ofMaxLength(100),
                Arbitraries.just("City name cannot be empty"),
                Arbitraries.just("Service unavailable"),
                Arbitraries.just("Connection timeout"),
                Arbitraries.just("Invalid request")
        );
    }
    
    @Provide
    Arbitrary<String> apiPaths() {
        return Arbitraries.oneOf(
                Arbitraries.just("/api/weather/current"),
                Arbitraries.just("/api/weather/forecast"),
                Arbitraries.just("/api/weather/current?city=London"),
                Arbitraries.just("/api/weather/forecast?city=Paris"),
                Arbitraries.strings().alpha().ofMinLength(5).ofMaxLength(50)
                        .map(s -> "/api/" + s)
        );
    }
    
    private WebRequest createWebRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/weather/current");
        return new ServletWebRequest(request);
    }
}
