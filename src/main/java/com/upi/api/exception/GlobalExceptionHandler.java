package com.upi.api.exception;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<String> notFound(AccountNotFoundException ex){ return ResponseEntity.status(404).body(ex.getMessage()); }
    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<String> insufficient(InsufficientBalanceException ex){ return ResponseEntity.status(400).body(ex.getMessage()); }
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<String> invalid(InvalidCredentialsException ex){ return ResponseEntity.status(401).body(ex.getMessage()); }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> generic(Exception ex){ return ResponseEntity.status(500).body("Internal error: " + ex.getMessage()); }
}
