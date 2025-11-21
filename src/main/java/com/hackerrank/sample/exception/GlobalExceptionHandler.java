package com.hackerrank.sample.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import com.hackerrank.sample.dto.response.ErrorResponseDto;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.LocalDateTime;
import java.util.List;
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
