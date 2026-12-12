package com.codivora.education.vendingmachine.exception;

public class InsufficientChangeException extends RuntimeException {
  public InsufficientChangeException(String message) {
    super(message);
  }
}
