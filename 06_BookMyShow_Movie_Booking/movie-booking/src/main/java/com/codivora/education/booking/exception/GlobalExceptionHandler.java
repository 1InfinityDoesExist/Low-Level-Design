package com.codivora.education.booking.exception;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(SeatUnavailableException.class)
  public ResponseEntity<Map<String, String>> seatTaken(SeatUnavailableException exception) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(Map.of("error", "seat_unavailable", "reason", exception.getMessage()));
  }

  @ExceptionHandler(PaymentDeclinedException.class)
  public ResponseEntity<Map<String, String>> paymentDeclined(PaymentDeclinedException exception) {
    return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED)
        .body(Map.of("error", "payment_declined", "reason", exception.getMessage()));
  }

  @ExceptionHandler({ShowNotFoundException.class, BookingNotFoundException.class})
  public ResponseEntity<Map<String, String>> notFound(RuntimeException exception) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(Map.of("error", "not_found", "reason", exception.getMessage()));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException exception) {
    return ResponseEntity.badRequest()
        .body(Map.of("error", "bad_request", "reason", exception.getMessage()));
  }
}
