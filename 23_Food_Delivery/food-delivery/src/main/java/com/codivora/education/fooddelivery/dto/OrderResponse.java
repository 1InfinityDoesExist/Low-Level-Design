package com.codivora.education.fooddelivery.dto;

import com.codivora.education.fooddelivery.domain.Order;
import java.util.List;

public record OrderResponse(
    String orderId,
    String state,
    String itemsTotal,
    String agent,
    String bill,
    List<String> history) {
  public static OrderResponse from(Order order) {
    List<String> history =
        order.history().stream()
            .map(record -> record.from() + "->" + record.to() + " by " + record.actor())
            .toList();
    return new OrderResponse(
        order.id(),
        order.state().name(),
        order.itemsTotal().toString(),
        order.agent().map(agent -> agent.name()).orElse(null),
        order.bill().map(bill -> bill.toString()).orElse(null),
        history);
  }
}
