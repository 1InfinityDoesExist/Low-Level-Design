package com.codivora.education.fooddelivery.controller;

import com.codivora.education.fooddelivery.exception.IllegalOrderTransitionException;
import com.codivora.education.fooddelivery.exception.ItemUnavailableException;
import com.codivora.education.fooddelivery.exception.NoAgentAvailableException;
import com.codivora.education.fooddelivery.exception.OrderNotFoundException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class DeliveryExceptionHandler {
  @ExceptionHandler(OrderNotFoundException.class)
  public ResponseEntity<Map<String, String>> notFound(OrderNotFoundException exception) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(Map.of("error", "order_not_found", "reason", exception.getMessage()));
  }

  @ExceptionHandler(IllegalOrderTransitionException.class)
  public ResponseEntity<Map<String, String>> illegalTransition(
      IllegalOrderTransitionException exception) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(Map.of("error", "illegal_transition", "reason", exception.getMessage()));
  }

  @ExceptionHandler(ItemUnavailableException.class)
  public ResponseEntity<Map<String, Object>> unavailable(ItemUnavailableException exception) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(Map.of("error", "items_unavailable", "items", exception.items()));
  }

  @ExceptionHandler(NoAgentAvailableException.class)
  public ResponseEntity<Map<String, String>> noAgent(NoAgentAvailableException exception) {
    return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
        .body(Map.of("error", "no_agent", "reason", exception.getMessage()));
  }

  @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
  public ResponseEntity<Map<String, String>> badRequest(RuntimeException exception) {
    return ResponseEntity.badRequest()
        .body(Map.of("error", "bad_request", "reason", exception.getMessage()));
  }
}
