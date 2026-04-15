package com.taskflow.exception;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> nf(ResourceNotFoundException ex) { 
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "not found")); 

    }
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<Map<String, String>> fb(ForbiddenException ex) { 
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "forbidden")); 
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> val(MethodArgumentNotValidException ex) {
        Map<String, String> f = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e -> f.put(e.getField(), e.getDefaultMessage()));
        return ResponseEntity.badRequest().body(Map.of("error", "validation failed", "fields", f));
    }
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, String>> bad(BadCredentialsException ex) { 
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized")); 

    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> iae(IllegalArgumentException ex) {
        if ("EMAIL_ALREADY_IN_USE".equals(ex.getMessage())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "validation failed", "fields", Map.of("email", "already in use")));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "validation failed", "fields", Map.of("request", ex.getMessage())));
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> ex(Exception ex) { 
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "internal server error")); 
    }
}
