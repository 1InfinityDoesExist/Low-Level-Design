package com.codivora.education.fooddelivery.exception;

public class NoAgentAvailableException extends RuntimeException {
  public NoAgentAvailableException(String orderId) {
    super("no delivery agent available for order " + orderId);
  }
}
