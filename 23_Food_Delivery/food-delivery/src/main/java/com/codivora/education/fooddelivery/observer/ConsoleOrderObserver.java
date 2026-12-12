package com.codivora.education.fooddelivery.observer;

public final class ConsoleOrderObserver implements OrderObserver {
  private final String audience;

  public ConsoleOrderObserver(String audience) {
    this.audience = audience;
  }

  @Override
  public void onOrderEvent(OrderEvent event) {
    System.out.println(
        "    ["
            + audience
            + "] order "
            + event.orderId()
            + " -> "
            + event.state()
            + " by "
            + event.actor()
            + " ("
            + event.detail()
            + ")");
  }
}
