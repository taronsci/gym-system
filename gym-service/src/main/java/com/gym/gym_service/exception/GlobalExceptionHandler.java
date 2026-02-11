package com.gym.gym_service.exception;

//import feign.FeignException;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<String> handleEntityNotFound(EntityNotFoundException ex) {
        log.warn("Returning 404 NOT FOUND: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ex.getMessage());
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<String> handleInvalidVerification(InvalidCredentialsException ex) {
        log.warn("Returning 401 UNAUTHORIZED: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ex.getMessage());
    }

    @ExceptionHandler(ResourceConflictException.class)
    public ResponseEntity<String> handleNotIdempotentRequest(ResourceConflictException ex) {
        log.warn("Returning 409 CONFLICT: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleRequestDataConstraintViolation(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        log.warn("Returning 400 BAD REQUEST: {}", ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errors);
    }

//    @ExceptionHandler(FeignException.NotFound.class)
//    public ResponseEntity<String> handleFeignEntityNotFound(FeignException.NotFound ex) {
//        log.warn("Returning 404 NOT FOUND from downstream service: {}", ex.getMessage());
//
//        String message = extractMessageFromFeign(ex.getMessage());
//        return ResponseEntity
//                .status(HttpStatus.NOT_FOUND)
//                .body(String.format("Downstream service: %s", message));
//    }

    @ExceptionHandler(ExternalServiceUnavailableException.class)
    public ResponseEntity<String> handleExternalServiceUUnavailable(ExternalServiceUnavailableException ex) {
        log.warn("Returning 409 CONFLICT because of downstream service unavailability: {}", ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(String.format("Downstream service: %s", ex.getMessage()));
    }

    private String extractMessageFromFeign(String feignMessage) {
        if (feignMessage == null || !feignMessage.contains("[")) {
            return "Resource not found in downstream service";
        }

        int lastOpen = feignMessage.lastIndexOf('[');
        int lastClose = feignMessage.lastIndexOf(']');
        if (lastOpen >= 0 && lastClose > lastOpen) {
            return feignMessage.substring(lastOpen + 1, lastClose);
        }

        return "Resource not found in downstream service";
    }
}
