package com.codivora.education.cart.dto;

import com.codivora.education.cart.order.Order;
import java.util.List;

public record OrderView(
    String orderId, String status, List<LineView> lines, BreakdownView pricing) {
  public static OrderView from(Order order) {
    List<LineView> lines = order.lines().stream().map(LineView::from).toList();
    return new OrderView(
        order.id(), order.status().name(), lines, BreakdownView.from(order.breakdown()));
  }
}
