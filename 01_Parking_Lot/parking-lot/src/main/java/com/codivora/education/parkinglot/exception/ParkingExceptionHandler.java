package com.codivora.education.parkinglot.exception;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ParkingExceptionHandler {
  @ExceptionHandler(LotFullException.class)
  public ResponseEntity<Map<String, String>> lotFull(LotFullException exception) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(Map.of("error", "lot_full", "reason", exception.getMessage()));
  }

  @ExceptionHandler(InvalidTicketException.class)
  public ResponseEntity<Map<String, String>> invalidTicket(InvalidTicketException exception) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(Map.of("error", "invalid_ticket", "reason", exception.getMessage()));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, String>> badInput(IllegalArgumentException exception) {
    return ResponseEntity.badRequest()
        .body(Map.of("error", "bad_request", "reason", exception.getMessage()));
  }
}
