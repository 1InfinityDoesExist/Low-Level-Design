package com.codivora.education.fooddelivery.exception;

public class OrderNotFoundException extends RuntimeException {
  public OrderNotFoundException(String orderId) {
    super("no order " + orderId);
  }
}
