package com.codivora.education.hotel.exception;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class HotelExceptionHandler {
  @ExceptionHandler(NoAvailabilityException.class)
  public ResponseEntity<Map<String, String>> noAvailability(NoAvailabilityException exception) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(Map.of("error", "no_availability", "reason", exception.getMessage()));
  }

  @ExceptionHandler(BookingNotFoundException.class)
  public ResponseEntity<Map<String, String>> notFound(BookingNotFoundException exception) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(Map.of("error", "booking_not_found", "reason", exception.getMessage()));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, String>> badInput(IllegalArgumentException exception) {
    return ResponseEntity.badRequest()
        .body(Map.of("error", "bad_request", "reason", exception.getMessage()));
  }

  @ExceptionHandler(IllegalStateException.class)
  public ResponseEntity<Map<String, String>> badState(IllegalStateException exception) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(Map.of("error", "invalid_state", "reason", exception.getMessage()));
  }
}
