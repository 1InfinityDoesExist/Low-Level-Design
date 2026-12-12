package com.codivora.education.cart.dto;

import com.codivora.education.cart.domain.Cart;
import com.codivora.education.cart.pricing.PriceBreakdown;
import java.util.List;

public record CartView(String cartId, String status, List<LineView> items, BreakdownView pricing) {
  public static CartView from(Cart cart, PriceBreakdown breakdown) {
    List<LineView> lines = cart.items().stream().map(LineView::from).toList();
    return new CartView(cart.id(), cart.status().name(), lines, BreakdownView.from(breakdown));
  }
}
