package com.hackerrank.sample.exception;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import com.hackerrank.sample.dto.response.ErrorResponseDto;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

  @ExceptionHandler(ItemNotFoundException.class)
  public ResponseEntity<ErrorResponseDto> handleItemNotFound(ItemNotFoundException ex) {
    log.error("Item not found: {}", ex.getMessage());

    ErrorResponseDto error = ErrorResponseDto.builder()
            .message(ex.getMessage())
            .error("ITEM_NOT_FOUND")
            .status(HttpStatus.NOT_FOUND.value())
            .timestamp(LocalDateTime.now())
            .build();

    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
  }

  @ExceptionHandler(UserNotFoundException.class)
  public ResponseEntity<ErrorResponseDto> handleUserNotFound(UserNotFoundException ex) {
    log.error("User not found: {}", ex.getMessage());

    ErrorResponseDto error = ErrorResponseDto.builder()
            .message(ex.getMessage())
            .error("USER_NOT_FOUND")
            .status(HttpStatus.NOT_FOUND.value())
            .timestamp(LocalDateTime.now())
            .build();

    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
  }

  @ExceptionHandler(UnauthorizedException.class)
  public ResponseEntity<ErrorResponseDto> handleUnauthorized(UnauthorizedException ex) {
    log.error("Unauthorized: {}", ex.getMessage());

    ErrorResponseDto error = ErrorResponseDto.builder()
            .message(ex.getMessage())
            .error("UNAUTHORIZED")
            .status(HttpStatus.FORBIDDEN.value())
            .timestamp(LocalDateTime.now())
            .build();

    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
  }

  // Para validaciones en @PathVariable y @RequestParam
  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ErrorResponseDto> handleConstraintViolation(
          ConstraintViolationException ex) {

    List<String> details = new ArrayList<>();
    ex.getConstraintViolations().forEach(violation -> {
      String propertyPath = violation.getPropertyPath().toString();
      // Extrae solo el nombre del parámetro (ej: "getUserById.id" -> "id")
      String fieldName = propertyPath.substring(propertyPath.lastIndexOf('.') + 1);
      String detail = fieldName + ": " + violation.getMessage();
      details.add(detail);
    });

    ErrorResponseDto errorResponse = ErrorResponseDto.builder()
            .message("Validation failed")
            .error("VALIDATION_ERROR")
            .status(HttpStatus.BAD_REQUEST.value())
            .timestamp(LocalDateTime.now())
            .details(details)
            .build();


    return ResponseEntity.badRequest().body(errorResponse);
  }

  @ExceptionHandler(ValidationException.class)
  public ResponseEntity<ErrorResponseDto> ValidationException(ValidationException ex) {
    log.error("VALIDATION_ERROR: {}", ex.getMessage());


    ErrorResponseDto error = ErrorResponseDto.builder()
            .message(ex.getMessage())
            .error("VALIDATION_ERROR")
            .status(HttpStatus.BAD_REQUEST.value())
            .timestamp(LocalDateTime.now())
            .build();

    return ResponseEntity.badRequest().body(error);
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<ErrorResponseDto> AccessDeniedException(AccessDeniedException ex) {
    log.error("UNAUTHORIZED_ERROR: {}", ex.getMessage());


    ErrorResponseDto error = ErrorResponseDto.builder()
            .message(ex.getMessage())
            .error("UNAUTHORIZED_ERROR")
            .status(HttpStatus.FORBIDDEN.value())
            .timestamp(LocalDateTime.now())
            .build();

    return ResponseEntity.status(403).body(error);
  }


  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ErrorResponseDto> DataIntegrityViolationException(DataIntegrityViolationException ex) {
    log.error("DATA_INTEGRITY_ERROR: {}", ex.getMessage());

    ErrorResponseDto error = ErrorResponseDto.builder()
            .message("Error de integridad de datos")
            .error("DATA_INTEGRITY_ERROR")
            .status(HttpStatus.BAD_REQUEST.value())
            .timestamp(LocalDateTime.now())
            .build();

    return ResponseEntity.badRequest().body(error);
  }

  @ExceptionHandler(MissingServletRequestParameterException.class)
  public ResponseEntity<ErrorResponseDto> handleMissingParameterErrors(MissingServletRequestParameterException ex) {
    log.error("MISSING_PARAMETER_ERROR: {}", ex.getMessage());

    ErrorResponseDto error = ErrorResponseDto.builder()
            .message(ex.getMessage())
            .error("MISSING_PARAMETER_ERROR")
            .status(HttpStatus.BAD_REQUEST.value())
            .timestamp(LocalDateTime.now())
            .build();

    return ResponseEntity.badRequest().body(error);
  }


  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ErrorResponseDto> handleValidationTypeError(MethodArgumentTypeMismatchException ex) {
    log.error("VALIDATION_TYPE_ERROR: {}", ex.getMessage());


    ErrorResponseDto error = ErrorResponseDto.builder()
            .message(ex.getMessage())
            .error("VALIDATION_TYPE_ERROR")
            .status(HttpStatus.BAD_REQUEST.value())
            .timestamp(LocalDateTime.now())
            .build();

    return ResponseEntity.badRequest().body(error);
  }


  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponseDto> handleValidationErrors(MethodArgumentNotValidException ex) {
    log.error("Validation error: {}", ex.getMessage());

    List<String> details = ex.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.toList());

    ErrorResponseDto error = ErrorResponseDto.builder()
            .message("Validation failed")
            .error("VALIDATION_ERROR")
            .status(HttpStatus.BAD_REQUEST.value())
            .timestamp(LocalDateTime.now())
            .details(details)
            .build();

    return ResponseEntity.badRequest().body(error);
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ErrorResponseDto> handleIllegalArgument(IllegalArgumentException ex) {
    log.error("Illegal argument: {}", ex.getMessage());

    ErrorResponseDto error = ErrorResponseDto.builder()
            .message(ex.getMessage())
            .error("BAD_REQUEST")
            .status(HttpStatus.BAD_REQUEST.value())
            .timestamp(LocalDateTime.now())
            .build();

    return ResponseEntity.badRequest().body(error);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponseDto> handleGeneralError(Exception ex) {
    log.error("Unexpected error: ", ex);

    ErrorResponseDto error = ErrorResponseDto.builder()
            .message("An unexpected error occurred")
            .error("INTERNAL_SERVER_ERROR")
            .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
            .timestamp(LocalDateTime.now())
            .build();

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
  }




}
