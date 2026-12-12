package com.codivora.education.vendingmachine.exception;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class VendingExceptionHandler {
  @ExceptionHandler(InsufficientFundsException.class)
  public ResponseEntity<Map<String, String>> insufficientFunds(InsufficientFundsException e) {
    return conflict("insufficient_funds", e.getMessage());
  }

  @ExceptionHandler(OutOfStockException.class)
  public ResponseEntity<Map<String, String>> outOfStock(OutOfStockException e) {
    return conflict("out_of_stock", e.getMessage());
  }

  @ExceptionHandler(InsufficientChangeException.class)
  public ResponseEntity<Map<String, String>> insufficientChange(InsufficientChangeException e) {
    return conflict("insufficient_change", e.getMessage());
  }

  @ExceptionHandler(IllegalStateException.class)
  public ResponseEntity<Map<String, String>> illegalState(IllegalStateException e) {
    return conflict("illegal_transition", e.getMessage());
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, String>> badInput(IllegalArgumentException e) {
    return ResponseEntity.badRequest()
        .body(Map.of("error", "bad_request", "reason", e.getMessage()));
  }

  private ResponseEntity<Map<String, String>> conflict(String error, String reason) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(Map.of("error", error, "reason", reason));
  }
}
