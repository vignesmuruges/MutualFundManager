package com.assessment.mutualfundmanager.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MutualFundManagerException.class)
    public ResponseEntity<ErrorResponse> handleMutualFundManagerException(
            MutualFundManagerException ex, WebRequest request) {
        ErrorResponse errorResponse =
                new ErrorResponse(
                        LocalDateTime.now(),
                        ex.getStatusCode(),
                        ex.getErrorType(),
                        ex.getMessage(),
                        request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(errorResponse, HttpStatus.valueOf(ex.getStatusCode()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex, WebRequest request) {
        ErrorResponse errorResponse =
                new ErrorResponse(
                        LocalDateTime.now(),
                        HttpStatus.INTERNAL_SERVER_ERROR.value(),
                        "Internal Server Error",
                        ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred",
                        request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public record ErrorResponse(
            LocalDateTime timestamp, int status, String error, String message, String path) {}
}
