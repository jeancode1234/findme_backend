package com.example.findme_api.exception;

import com.example.findme_api.controller.ApiResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ApiResponse<Void>> handleEmailAlreadyExists(EmailAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.<Void>builder()
                        .success(false)
                        .error(ApiResponse.ErrorResponse.builder()
                                .code("EMAIL_ALREADY_EXISTS")
                                .message(ex.getMessage())
                                .build())
                        .build());
    }
    
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidCredentials(InvalidCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.<Void>builder()
                        .success(false)
                        .error(ApiResponse.ErrorResponse.builder()
                                .code("INVALID_CREDENTIALS")
                                .message(ex.getMessage())
                                .build())
                        .build());
    }
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.<Void>builder()
                        .success(false)
                        .error(ApiResponse.ErrorResponse.builder()
                                .code("NOT_FOUND")
                                .message(ex.getMessage())
                                .build())
                        .build());
    }
    
    @ExceptionHandler(AddressLimitReachedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAddressLimitReached(AddressLimitReachedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.<Void>builder()
                        .success(false)
                        .error(ApiResponse.ErrorResponse.builder()
                                .code("ADDRESS_LIMIT_REACHED")
                                .message(ex.getMessage())
                                .build())
                        .build());
    }
    
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ApiResponse<Void>> handleForbidden(ForbiddenException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.<Void>builder()
                        .success(false)
                        .error(ApiResponse.ErrorResponse.builder()
                                .code("FORBIDDEN")
                                .message(ex.getMessage())
                                .build())
                        .build());
    }
    
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.<Void>builder()
                        .success(false)
                        .error(ApiResponse.ErrorResponse.builder()
                                .code("FORBIDDEN")
                                .message("Accès réservé aux administrateurs.")
                                .build())
                        .build());
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fieldError -> fieldError.getDefaultMessage() != null ? fieldError.getDefaultMessage() : "Invalid value",
                        (existing, replacement) -> existing
                ));
        
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(ApiResponse.<Void>builder()
                        .success(false)
                        .error(ApiResponse.ErrorResponse.builder()
                                .code("VALIDATION_ERROR")
                                .message("Certains champs sont invalides.")
                                .fields(errors)
                                .build())
                        .build());
    }
    
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(ConstraintViolationException ex) {
        Map<String, String> errors = new HashMap<>();
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            String propertyPath = violation.getPropertyPath().toString();
            String fieldName = propertyPath.substring(propertyPath.lastIndexOf('.') + 1);
            errors.put(fieldName, violation.getMessage());
        }
        
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(ApiResponse.<Void>builder()
                        .success(false)
                        .error(ApiResponse.ErrorResponse.builder()
                                .code("VALIDATION_ERROR")
                                .message("Certains champs sont invalides.")
                                .fields(errors)
                                .build())
                        .build());
    }
    
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.<Void>builder()
                        .success(false)
                        .error(ApiResponse.ErrorResponse.builder()
                                .code("INVALID_CREDENTIALS")
                                .message("Email ou mot de passe incorrect.")
                                .build())
                        .build());
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<Void>builder()
                        .success(false)
                        .error(ApiResponse.ErrorResponse.builder()
                                .code("INTERNAL_SERVER_ERROR")
                                .message("Une erreur inattendue s'est produite. Veuillez réessayer dans quelques instants.")
                                .build())
                        .build());
    }
}
