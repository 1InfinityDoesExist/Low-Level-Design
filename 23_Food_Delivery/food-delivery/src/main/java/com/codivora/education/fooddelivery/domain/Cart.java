package com.codivora.education.fooddelivery.domain;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Cart {
  private final Customer customer;
  private final Restaurant restaurant;
  private final Map<String, Integer> quantities = new LinkedHashMap<>();

  public Cart(Customer customer, Restaurant restaurant) {
    this.customer = customer;
    this.restaurant = restaurant;
  }

  public Customer customer() {
    return customer;
  }

  public Restaurant restaurant() {
    return restaurant;
  }

  public Cart addItem(String itemId, int quantity) {
    MenuItem item =
        restaurant
            .item(itemId)
            .orElseThrow(() -> new IllegalArgumentException("no item " + itemId + " on menu"));
    if (quantity <= 0) {
      throw new IllegalArgumentException("quantity must be positive");
    }
    quantities.merge(item.id(), quantity, Integer::sum);
    return this;
  }

  public List<String> unavailableItems() {
    return quantities.keySet().stream()
        .map(itemId -> restaurant.item(itemId).orElseThrow())
        .filter(item -> !item.isAvailable())
        .map(MenuItem::name)
        .toList();
  }

  public List<OrderLine> snapshot() {
    return quantities.entrySet().stream()
        .map(
            entry -> {
              MenuItem item = restaurant.item(entry.getKey()).orElseThrow();
              return new OrderLine(item.id(), item.name(), item.price(), entry.getValue());
            })
        .toList();
  }

  public boolean isEmpty() {
    return quantities.isEmpty();
  }

  public Money total() {
    return snapshot().stream().map(OrderLine::lineTotal).reduce(Money.zero(), Money::plus);
  }
}
