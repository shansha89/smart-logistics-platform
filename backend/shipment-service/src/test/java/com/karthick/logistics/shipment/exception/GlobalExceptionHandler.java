package com.karthick.logistics.shipment.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    @Test
    void shouldReturnInternalServerError() {

        // Arrange
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        HttpServletRequest request = mock(HttpServletRequest.class);

        when(request.getRequestURI())
                .thenReturn("/api/shipments/test");

        Exception exception =
                new RuntimeException("Database connection failed");

        // Act
        ProblemDetail response =
                handler.handleGeneralException(exception, request);

        // Assert
        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                response.getStatus()
        );

        assertEquals(
                "Internal Server Error",
                response.getTitle()
        );

        assertEquals(
                "An unexpected error occurred",
                response.getDetail()
        );

        assertEquals(
                "/api/shipments/test",
                response.getInstance().toString()
        );
    }
}