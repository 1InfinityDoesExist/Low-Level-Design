package com.codivora.education.cart.exception;

import com.codivora.education.cart.domain.PriceChange;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class CartExceptionHandler {
  @ExceptionHandler(CartNotFoundException.class)
  public ResponseEntity<Map<String, Object>> notFound(CartNotFoundException exception) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(Map.of("error", "cart_not_found", "reason", exception.getMessage()));
  }

  @ExceptionHandler(EmptyCartException.class)
  public ResponseEntity<Map<String, Object>> empty(EmptyCartException exception) {
    return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
        .body(Map.of("error", "empty_cart", "reason", exception.getMessage()));
  }

  @ExceptionHandler(OutOfStockException.class)
  public ResponseEntity<Map<String, Object>> outOfStock(OutOfStockException exception) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(Map.of("error", "out_of_stock", "reason", exception.getMessage()));
  }

  @ExceptionHandler(PriceChangedException.class)
  public ResponseEntity<Map<String, Object>> priceChanged(PriceChangedException exception) {
    List<Map<String, String>> drift =
        exception.changes().stream().map(CartExceptionHandler::describe).toList();
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(Map.of("error", "price_changed", "reason", exception.getMessage(), "changes", drift));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, Object>> badInput(IllegalArgumentException exception) {
    return ResponseEntity.badRequest()
        .body(Map.of("error", "bad_request", "reason", exception.getMessage()));
  }

  @ExceptionHandler(IllegalStateException.class)
  public ResponseEntity<Map<String, Object>> badState(IllegalStateException exception) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(Map.of("error", "invalid_state", "reason", exception.getMessage()));
  }

  private static Map<String, String> describe(PriceChange change) {
    return Map.of(
        "productId", change.productId(),
        "snapshotPrice", change.snapshotPrice().toString(),
        "currentPrice", change.currentPrice().toString());
  }
}
