package com.logistic.courier.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.logistic.courier.util.ResponseStructure;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ResponseStructure<Void>> handleNotFound(ResourceNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler({
            DuplicateResourceException.class,
            InvalidStatusException.class,
            ResourceInUseException.class,
            AgentUnavailableException.class})
    public ResponseEntity<ResponseStructure<Void>> handleConflict(RuntimeException ex) {
        return error(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(InvalidInputException.class)
    public ResponseEntity<ResponseStructure<Void>> handleInvalidInput(InvalidInputException ex) {
        return error(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseStructure<Void>> handleValidation(
            MethodArgumentNotValidException ex) {

        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(FieldError::getDefaultMessage)
                .orElse("Invalid request.");
        return error(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ResponseStructure<Void>> handleUnreadableJson(
            HttpMessageNotReadableException ex) {

        return error(HttpStatus.BAD_REQUEST, "Request body is missing or not valid JSON.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ResponseStructure<Void>> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex) {

        return error(HttpStatus.BAD_REQUEST, "Invalid value for " + ex.getName() + ".");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ResponseStructure<Void>> handleDataIntegrity(
            DataIntegrityViolationException ex) {

        return error(HttpStatus.CONFLICT, "Request conflicts with existing data.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseStructure<Void>> handleUnexpected(Exception ex) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again.");
    }

    private ResponseEntity<ResponseStructure<Void>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(new ResponseStructure<>(status.value(), message, null));
    }
}
