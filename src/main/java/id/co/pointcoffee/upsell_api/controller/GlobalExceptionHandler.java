package id.co.pointcoffee.upsell_api.controller;


import jakarta.persistence.EntityExistsException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {

    record ApiError(String error, int status, String message, String path, OffsetDateTime timestamp, Map<String,Object> details) {}

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ApiError> handleNotFound(NoSuchElementException ex, org.springframework.web.context.request.WebRequest req) {
        return build(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), req);
    }

    @ExceptionHandler({EntityExistsException.class})
    public ResponseEntity<ApiError> handleConflict(RuntimeException ex, org.springframework.web.context.request.WebRequest req) {
        return build(HttpStatus.CONFLICT, "Conflict", ex.getMessage(), req);
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class, IllegalArgumentException.class})
    public ResponseEntity<ApiError> handleBadRequest(Exception ex, org.springframework.web.context.request.WebRequest req) {
        Map<String,Object> details = new HashMap<>();
        if (ex instanceof MethodArgumentNotValidException manv) {
            manv.getBindingResult().getFieldErrors().forEach(fe -> details.put(fe.getField(), fe.getDefaultMessage()));
        }
        return build(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), req, details);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleOther(Exception ex, org.springframework.web.context.request.WebRequest req) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", ex.getMessage(), req);
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String error, String message, org.springframework.web.context.request.WebRequest req) {
        return build(status, error, message, req, Map.of());
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String error, String message, org.springframework.web.context.request.WebRequest req, Map<String,Object> details) {
        var path = Optional.ofNullable(req.getDescription(false)).orElse("uri=?").replace("uri=", "");
        var body = new ApiError(error, status.value(), message, path, OffsetDateTime.now(), details.isEmpty()?null:details);
        return ResponseEntity.status(status).body(body);
    }
}
