package com.codivora.education.fooddelivery.observer;

public interface OrderObserver {
  void onOrderEvent(OrderEvent event);
}
