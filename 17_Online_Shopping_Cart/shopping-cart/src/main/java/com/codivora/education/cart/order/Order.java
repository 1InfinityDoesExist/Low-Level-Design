package com.codivora.education.cart.order;

import com.codivora.education.cart.pricing.PriceBreakdown;
import java.util.List;

public record Order(
    String id,
    String idempotencyKey,
    List<OrderLine> lines,
    PriceBreakdown breakdown,
    OrderStatus status) {
  public Order {
    lines = List.copyOf(lines);
  }
}
