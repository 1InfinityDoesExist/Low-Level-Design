package com.codivora.education.fooddelivery.exception;

import com.codivora.education.fooddelivery.domain.OrderState;

public class IllegalOrderTransitionException extends RuntimeException {
  public IllegalOrderTransitionException(String orderId, OrderState from, OrderState to) {
    super("order " + orderId + " cannot move " + from + " -> " + to);
  }
}
