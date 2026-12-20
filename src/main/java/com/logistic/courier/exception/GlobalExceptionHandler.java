package com.logistic.courier.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.logistic.courier.util.ResponseStructure;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ResponseStructure<Void>> handleNotFound(ResourceNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ResponseStructure<Void>> handleNoResource(NoResourceFoundException ex) {
        return error(HttpStatus.NOT_FOUND, "Resource not found.");
    }

    @ExceptionHandler({
            DuplicateResourceException.class,
            InvalidStatusException.class,
            ResourceInUseException.class,
            AgentUnavailableException.class,
            WarehouseCapacityExceededException.class})
    public ResponseEntity<ResponseStructure<Void>> handleConflict(RuntimeException ex) {
        return error(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ResponseStructure<Void>> handleOptimisticLock(
            ObjectOptimisticLockingFailureException ex) {

        log.warn("Optimistic locking conflict: {}", ex.getMessage());
        return error(HttpStatus.CONFLICT,
                "The resource was modified by another request. Please retry.");
    }

    @ExceptionHandler({InvalidInputException.class, IllegalArgumentException.class})
    public ResponseEntity<ResponseStructure<Void>> handleInvalidInput(RuntimeException ex) {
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

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ResponseStructure<Void>> handleMissingParameter(
            MissingServletRequestParameterException ex) {

        return error(HttpStatus.BAD_REQUEST,
                "Missing required request parameter: " + ex.getParameterName() + ".");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ResponseStructure<Void>> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex) {

        return error(HttpStatus.METHOD_NOT_ALLOWED,
                "HTTP method " + ex.getMethod() + " is not supported for this endpoint.");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ResponseStructure<Void>> handleMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException ex) {

        return error(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Content type is not supported.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ResponseStructure<Void>> handleDataIntegrity(
            DataIntegrityViolationException ex) {

        log.warn("Data integrity violation: {}", ex.getMessage());
        return error(HttpStatus.CONFLICT, "Request conflicts with existing data.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseStructure<Void>> handleUnexpected(Exception ex) {
        log.error("Unexpected error while processing request", ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again.");
    }

    private ResponseEntity<ResponseStructure<Void>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(new ResponseStructure<>(status.value(), message, null));
    }
}
