package com.example.transactions.exception;

import com.example.transactions.dto.ApiErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(ApiExceptionHandler.class);
    private static final String VALIDATION_MESSAGE = "Check the transaction fields and try again.";

    @ExceptionHandler(TransactionValidationException.class)
    ResponseEntity<ApiErrorResponse> handleValidation(TransactionValidationException exception) {
        return response(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", exception.getMessage(), exception.fieldErrors());
    }

    @ExceptionHandler(TransactionStorageException.class)
    ResponseEntity<ApiErrorResponse> handleStorage(TransactionStorageException exception) {
        LOGGER.error("Transaction storage operation failed: {}", exception.getMessage());
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "STORAGE_ERROR",
                "Transaction storage is unavailable. Try again later.", null);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiErrorResponse> handleUnexpected(Exception exception) {
        LOGGER.error("Unexpected request failure ({})", exception.getClass().getSimpleName());
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
                "An unexpected error occurred. Try again later.", null);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> fields = new HashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                fields.putIfAbsent(error.getField(), "This field is required."));
        return frameworkResponse(headers, status, "VALIDATION_ERROR", VALIDATION_MESSAGE, fields);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return frameworkResponse(headers, status, "INVALID_REQUEST",
                "Send a JSON object containing only the four supported fields.", null);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return frameworkResponse(headers, status, "UNSUPPORTED_MEDIA_TYPE", "Send Content-Type: application/json.", null);
    }

    private static ResponseEntity<Object> frameworkResponse(
            HttpHeaders headers, HttpStatusCode status, String code, String message, Map<String, String> fields) {
        return ResponseEntity.status(status).headers(headers).contentType(MediaType.APPLICATION_JSON)
                .body(new ApiErrorResponse(code, message, fields));
    }

    private static ResponseEntity<ApiErrorResponse> response(
            HttpStatus status, String code, String message, Map<String, String> fields) {
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON)
                .body(new ApiErrorResponse(code, message, fields));
    }
}
