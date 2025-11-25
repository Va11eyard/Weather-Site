package com.weather.controller;

import com.weather.dto.ErrorResponse;
import com.weather.exception.CityNotFoundException;
import com.weather.exception.ExternalApiException;
import com.weather.exception.GlobalExceptionHandler;
import com.weather.exception.InvalidInputException;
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
class ExceptionHandlingPropertyTest {
    
    private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();
    
    @Property(tries = 100)
    void allExceptions_ShouldBeCaughtAndHandled(
            @ForAll("anyWeatherException") Exception exception) {
        
        // Given
        WebRequest request = createMockRequest();
        
        // When - exception should not propagate, should be caught and handled
        ResponseEntity<ErrorResponse> response = null;
        Exception caughtException = null;
        
        try {
            response = handleException(exception, request);
        } catch (Exception e) {
            caughtException = e;
        }
        
        // Then
        assertNull(caughtException, "Exception should be caught by handler, not propagated");
        assertNotNull(response, "Handler should return a response");
        assertNotNull(response.getBody(), "Response should have an error body");
    }
    
    @Property(tries = 100)
    void allHandledExceptions_ShouldProduceErrorResponse(
            @ForAll("anyWeatherException") Exception exception) {
        
        // Given
        WebRequest request = createMockRequest();
        
        // When
        ResponseEntity<ErrorResponse> response = handleException(exception, request);
        
        // Then
        assertNotNull(response, "Handler should always return a response");
        assertNotNull(response.getBody(), "Response should always have a body");
        
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse.getTimestamp(), "Error response should have timestamp");
        assertNotNull(errorResponse.getStatus(), "Error response should have status");
        assertNotNull(errorResponse.getError(), "Error response should have error type");
        assertNotNull(errorResponse.getMessage(), "Error response should have message");
        assertNotNull(errorResponse.getPath(), "Error response should have path");
    }
    
    @Property(tries = 100)
    void exceptionHandling_ShouldBeConsistentAcrossMultipleCalls(
            @ForAll("anyWeatherException") Exception exception) {
        
        // Given
        WebRequest request = createMockRequest();
        
        // When - handle same exception multiple times
        ResponseEntity<ErrorResponse> response1 = handleException(exception, request);
        ResponseEntity<ErrorResponse> response2 = handleException(exception, request);
        
        // Then - responses should be consistent
        assertEquals(response1.getStatusCode(), response2.getStatusCode(),
                "Same exception should produce same status code");
        
        ErrorResponse error1 = response1.getBody();
        ErrorResponse error2 = response2.getBody();
        
        assertNotNull(error1);
        assertNotNull(error2);
        
        assertEquals(error1.getStatus(), error2.getStatus(),
                "Same exception should produce same status");
        assertEquals(error1.getError(), error2.getError(),
                "Same exception should produce same error type");
        assertEquals(error1.getMessage(), error2.getMessage(),
                "Same exception should produce same message");
    }
    
    @Property(tries = 100)
    void exceptionHandling_ShouldMapToCorrectStatusCode(
            @ForAll("exceptionWithExpectedStatus") ExceptionStatusPair pair) {
        
        // Given
        WebRequest request = createMockRequest();
        
        // When
        ResponseEntity<ErrorResponse> response = handleException(pair.exception, request);
        
        // Then
        assertEquals(pair.expectedStatus, response.getStatusCode().value(),
                String.format("%s should map to status %d", 
                        pair.exception.getClass().getSimpleName(), pair.expectedStatus));
        
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals(pair.expectedStatus, errorResponse.getStatus(),
                "Status in body should match HTTP status");
    }
    
    @Property(tries = 100)
    void centralizedHandler_ShouldHandleAllExceptionTypes(
            @ForAll("anyWeatherException") Exception exception) {
        
        // Given
        WebRequest request = createMockRequest();
        
        // When
        ResponseEntity<ErrorResponse> response = handleException(exception, request);
        
        // Then - verify handler processed the exception
        assertNotNull(response, "Handler should process all exception types");
        assertTrue(response.getStatusCode().isError(), 
                "Handler should return error status code");
        
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        
        // Verify error response is properly formatted
        assertTrue(errorResponse.getStatus() >= 400 && errorResponse.getStatus() < 600,
                "Status should be in error range");
        assertFalse(errorResponse.getMessage().isEmpty(), 
                "Error message should not be empty");
        assertFalse(errorResponse.getError().isEmpty(), 
                "Error type should not be empty");
    }
    
    @Property(tries = 100)
    void exceptionHandling_ShouldPreserveOriginalMessage(
            @ForAll("errorMessages") String originalMessage) {
        
        // Given
        InvalidInputException exception = new InvalidInputException(originalMessage);
        WebRequest request = createMockRequest();
        
        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleInvalidInputException(exception, request);
        
        // Then
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals(originalMessage, errorResponse.getMessage(),
                "Original exception message should be preserved in error response");
    }
    
    @Provide
    Arbitrary<Exception> anyWeatherException() {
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
    Arbitrary<ExceptionStatusPair> exceptionWithExpectedStatus() {
        return Arbitraries.oneOf(
                Arbitraries.strings().alpha().ofMinLength(5).ofMaxLength(50)
                        .map(msg -> new ExceptionStatusPair(new InvalidInputException(msg), 400)),
                Arbitraries.strings().alpha().ofMinLength(3).ofMaxLength(30)
                        .map(city -> new ExceptionStatusPair(new CityNotFoundException(city), 404)),
                Arbitraries.strings().alpha().ofMinLength(5).ofMaxLength(50)
                        .map(msg -> new ExceptionStatusPair(new ExternalApiException(msg), 502)),
                Arbitraries.strings().alpha().ofMinLength(5).ofMaxLength(50)
                        .map(msg -> new ExceptionStatusPair(new RuntimeException(msg), 500))
        );
    }
    
    @Provide
    Arbitrary<String> errorMessages() {
        return Arbitraries.strings().alpha().ofMinLength(5).ofMaxLength(100);
    }
    
    private WebRequest createMockRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/weather/current");
        return new ServletWebRequest(request);
    }
    
    private ResponseEntity<ErrorResponse> handleException(Exception exception, WebRequest request) {
        if (exception instanceof InvalidInputException) {
            return exceptionHandler.handleInvalidInputException((InvalidInputException) exception, request);
        } else if (exception instanceof CityNotFoundException) {
            return exceptionHandler.handleCityNotFoundException((CityNotFoundException) exception, request);
        } else if (exception instanceof ExternalApiException) {
            return exceptionHandler.handleExternalApiException((ExternalApiException) exception, request);
        } else {
            return exceptionHandler.handleGlobalException(exception, request);
        }
    }
    
    private static class ExceptionStatusPair {
        final Exception exception;
        final int expectedStatus;
        
        ExceptionStatusPair(Exception exception, int expectedStatus) {
            this.exception = exception;
            this.expectedStatus = expectedStatus;
        }
    }
}
