package com.codivora.education.paymentgw.controller;

import com.codivora.education.paymentgw.exception.IllegalTransactionStateException;
import com.codivora.education.paymentgw.exception.RefundNotAllowedException;
import com.codivora.education.paymentgw.exception.TransactionNotFoundException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class PaymentExceptionHandler {
  @ExceptionHandler(TransactionNotFoundException.class)
  public ResponseEntity<Map<String, String>> notFound(TransactionNotFoundException exception) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(Map.of("error", "transaction_not_found", "reason", exception.getMessage()));
  }

  @ExceptionHandler(IllegalTransactionStateException.class)
  public ResponseEntity<Map<String, String>> illegalState(
      IllegalTransactionStateException exception) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(Map.of("error", "illegal_state", "reason", exception.getMessage()));
  }

  @ExceptionHandler(RefundNotAllowedException.class)
  public ResponseEntity<Map<String, String>> refund(RefundNotAllowedException exception) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(Map.of("error", "refund_not_allowed", "reason", exception.getMessage()));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException exception) {
    return ResponseEntity.badRequest()
        .body(Map.of("error", "bad_request", "reason", exception.getMessage()));
  }
}
