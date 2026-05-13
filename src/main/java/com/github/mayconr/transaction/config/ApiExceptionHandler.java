package com.github.mayconr.transaction.config;

import com.github.mayconr.transaction.service.exception.ExchangeRateNotFoundException;
import com.github.mayconr.transaction.service.exception.ExchangeRateTooOldException;
import com.github.mayconr.transaction.service.exception.LockUnavailableException;
import com.github.mayconr.transaction.service.exception.TransactionFailedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    public record ErrorResponse(int status,
                                String error,
                                String message){}

    @ExceptionHandler({ExchangeRateNotFoundException.class, ExchangeRateTooOldException.class})
    public ResponseEntity<ErrorResponse> handleExchangeRateNotFound(Exception ex) {
        return toResponseEntity(ex, HttpStatus.UNPROCESSABLE_CONTENT);
    }

    @ExceptionHandler({TransactionFailedException.class})
    public ResponseEntity<ErrorResponse> handleTransactionFailed(Exception ex) {
        return toResponseEntity(ex, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({LockUnavailableException.class})
    public ResponseEntity<?> LockUnavailable(LockUnavailableException ex) {
        return switch (ex.getStatus()) {
            case FAILED -> toResponseEntity(ex, HttpStatus.SERVICE_UNAVAILABLE);
            case PROCESSING, SUCCESS ->  toResponseEntity(ex, HttpStatus.CONFLICT);
        };
    }

    private ResponseEntity<ErrorResponse> toResponseEntity(Exception ex, HttpStatus status) {
        final var response = new ErrorResponse(status.value(), "Unable to process transaction", ex.getMessage());
        return ResponseEntity
                .status(status)
                .body(response);
    }
}
