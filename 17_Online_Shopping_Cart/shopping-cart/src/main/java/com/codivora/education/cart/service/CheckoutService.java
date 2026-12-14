package com.codivora.education.cart.service;

import com.codivora.education.cart.catalog.ProductCatalog;
import com.codivora.education.cart.domain.Cart;
import com.codivora.education.cart.domain.CartItem;
import com.codivora.education.cart.domain.PriceChange;
import com.codivora.education.cart.domain.Product;
import com.codivora.education.cart.exception.EmptyCartException;
import com.codivora.education.cart.exception.OutOfStockException;
import com.codivora.education.cart.exception.PriceChangedException;
import com.codivora.education.cart.inventory.InventoryService;
import com.codivora.education.cart.order.Order;
import com.codivora.education.cart.order.OrderLine;
import com.codivora.education.cart.order.OrderStatus;
import com.codivora.education.cart.pricing.PriceBreakdown;
import com.codivora.education.cart.pricing.PricingPipeline;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class CheckoutService {
  private final ProductCatalog catalog;
  private final InventoryService inventory;
  private final PricingPipeline pipeline;
  private final ConcurrentHashMap<String, Order> ordersByKey = new ConcurrentHashMap<>();

  public CheckoutService(
      ProductCatalog catalog, InventoryService inventory, PricingPipeline pipeline) {
    this.catalog = catalog;
    this.inventory = inventory;
    this.pipeline = pipeline;
  }

  public Order checkout(Cart cart, String idempotencyKey) {
    return ordersByKey.computeIfAbsent(idempotencyKey, key -> placeOrder(cart, key));
  }

  private Order placeOrder(Cart cart, String idempotencyKey) {
    if (cart.isEmpty()) {
      throw new EmptyCartException("cannot checkout an empty cart");
    }
    List<PriceChange> drift = revalidatePrices(cart);
    if (!drift.isEmpty()) {
      throw new PriceChangedException(drift);
    }
    claimStockOrThrow(cart);
    PriceBreakdown breakdown = pipeline.price(cart);
    List<OrderLine> lines = freezeLines(cart);
    cart.markConverted();
    return new Order(
        UUID.randomUUID().toString(), idempotencyKey, lines, breakdown, OrderStatus.PLACED);
  }

  private List<PriceChange> revalidatePrices(Cart cart) {
    return cart.items().stream().map(this::priceDrift).flatMap(Optional::stream).toList();
  }

  private Optional<PriceChange> priceDrift(CartItem item) {
    Product product = catalog.require(item.productId());
    return Optional.of(product.currentPrice())
        .filter(current -> !current.equals(item.unitPriceAtAdd()))
        .map(current -> new PriceChange(item.productId(), item.unitPriceAtAdd(), current));
  }

  private void claimStockOrThrow(Cart cart) {
    List<CartItem> claimed = new ArrayList<>();
    for (CartItem item : cart.items()) {
      if (inventory.tryClaim(item.productId(), item.quantity())) {
        claimed.add(item);
      } else {
        claimed.forEach(done -> inventory.release(done.productId(), done.quantity()));
        throw new OutOfStockException(
            "out of stock: "
                + item.productId()
                + " (wanted "
                + item.quantity()
                + ", available "
                + inventory.available(item.productId())
                + ")");
      }
    }
  }

  private List<OrderLine> freezeLines(Cart cart) {
    return cart.items().stream()
        .map(
            item ->
                new OrderLine(
                    item.productId(),
                    item.name(),
                    item.quantity(),
                    item.unitPriceAtAdd(),
                    item.lineTotal()))
        .toList();
  }
}
