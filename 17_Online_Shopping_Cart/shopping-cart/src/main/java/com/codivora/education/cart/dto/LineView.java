package com.codivora.education.cart.dto;

import com.codivora.education.cart.domain.CartItem;
import com.codivora.education.cart.order.OrderLine;

public record LineView(
    String productId, String name, int quantity, String unitPrice, String lineTotal) {
  public static LineView from(CartItem item) {
    return new LineView(
        item.productId(),
        item.name(),
        item.quantity(),
        item.unitPriceAtAdd().toString(),
        item.lineTotal().toString());
  }

  public static LineView from(OrderLine line) {
    return new LineView(
        line.productId(),
        line.name(),
        line.quantity(),
        line.unitPrice().toString(),
        line.lineTotal().toString());
  }
}
