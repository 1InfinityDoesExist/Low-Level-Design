package com.codivora.education.fooddelivery.domain;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

public final class Order {
  private final String id;
  private final String customerId;
  private final String restaurantId;
  private final List<OrderLine> lines;
  private final Money itemsTotal;
  private final AtomicReference<OrderState> state;
  private final List<TransitionRecord> history = new CopyOnWriteArrayList<>();
  private volatile DeliveryAgent agent;
  private volatile Money bill;

  public Order(String id, String customerId, String restaurantId, List<OrderLine> lines) {
    if (lines == null || lines.isEmpty()) {
      throw new IllegalArgumentException("an order needs at least one line");
    }
    this.id = id;
    this.customerId = customerId;
    this.restaurantId = restaurantId;
    this.lines = List.copyOf(lines);
    this.itemsTotal =
        this.lines.stream().map(OrderLine::lineTotal).reduce(Money.zero(), Money::plus);
    this.state = new AtomicReference<>(OrderState.PLACED);
  }

  public String id() {
    return id;
  }

  public String customerId() {
    return customerId;
  }

  public String restaurantId() {
    return restaurantId;
  }

  public List<OrderLine> lines() {
    return lines;
  }

  public Money itemsTotal() {
    return itemsTotal;
  }

  public OrderState state() {
    return state.get();
  }

  public List<TransitionRecord> history() {
    return List.copyOf(history);
  }

  public Optional<DeliveryAgent> agent() {
    return Optional.ofNullable(agent);
  }

  public void assignAgent(DeliveryAgent assigned) {
    this.agent = assigned;
  }

  public Optional<Money> bill() {
    return Optional.ofNullable(bill);
  }

  public void setBill(Money finalBill) {
    this.bill = finalBill;
  }

  public boolean transitionTo(OrderState next, String actor) {
    OrderState current = state.get();
    if (!current.canTransitionTo(next)) {
      return false;
    }
    if (!state.compareAndSet(current, next)) {
      return false;
    }
    history.add(new TransitionRecord(current, next, actor, Instant.now()));
    return true;
  }
}
