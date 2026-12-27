package com.innowise.academy.user_service.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @Mock
    private HttpServletRequest request;

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleNotFound_shouldReturn404() {
        when(request.getRequestURI()).thenReturn("/api/users/1");

        ResponseEntity<ErrorResponse> response =
                handler.handleNotFound(new UserNotFoundException(1L), request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void handleMaxActiveCardsExceeded_shouldReturn409() {
        when(request.getRequestURI()).thenReturn("/api/users/1/cards");

        ResponseEntity<ErrorResponse> response =
                handler.handleMaxActiveCardsExceeded(
                        new MaxActiveCardsExceededException(1L, 5), request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void handleIllegalArgument_shouldReturn400() {
        when(request.getRequestURI()).thenReturn("/api/users");

        ResponseEntity<ErrorResponse> response =
                handler.handleIllegalArgument(new IllegalArgumentException("bad argument"), request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("bad argument", response.getBody().message());
    }

    @Test
    void handleIllegalState_shouldReturn409() {
        when(request.getRequestURI()).thenReturn("/api/users");

        ResponseEntity<ErrorResponse> response =
                handler.handleIllegalState(new IllegalStateException("bad state"), request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("bad state", response.getBody().message());
    }
}
