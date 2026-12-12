package com.codivora.education.cart.domain;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class Cart {
  private final String id;
  private final Optional<String> ownerId;
  private final Optional<String> guestToken;
  private final Region region;
  private final int maxPerCustomer;
  private final Map<String, CartItem> items = new LinkedHashMap<>();
  private final Set<String> appliedCoupons = new LinkedHashSet<>();
  private CartStatus status = CartStatus.ACTIVE;
  private long version = 0L;

  private Cart(
      String id,
      Optional<String> ownerId,
      Optional<String> guestToken,
      Region region,
      int maxPerCustomer) {
    this.id = Objects.requireNonNull(id, "id");
    this.ownerId = Objects.requireNonNull(ownerId, "ownerId");
    this.guestToken = Objects.requireNonNull(guestToken, "guestToken");
    this.region = Objects.requireNonNull(region, "region");
    if (maxPerCustomer <= 0) {
      throw new IllegalArgumentException("maxPerCustomer must be positive");
    }
    this.maxPerCustomer = maxPerCustomer;
  }

  public static Cart forOwner(String id, String ownerId, Region region, int maxPerCustomer) {
    return new Cart(id, Optional.of(ownerId), Optional.empty(), region, maxPerCustomer);
  }

  public static Cart forGuest(String id, String guestToken, Region region, int maxPerCustomer) {
    return new Cart(id, Optional.empty(), Optional.of(guestToken), region, maxPerCustomer);
  }

  public String id() {
    return id;
  }

  public Optional<String> ownerId() {
    return ownerId;
  }

  public Optional<String> guestToken() {
    return guestToken;
  }

  public Region region() {
    return region;
  }

  public int maxPerCustomer() {
    return maxPerCustomer;
  }

  public CartStatus status() {
    return status;
  }

  public long version() {
    return version;
  }

  public void addItem(Product product, int quantity) {
    requireActive();
    if (quantity <= 0) {
      throw new IllegalArgumentException("quantity must be positive");
    }
    CartItem existing = items.get(product.id());
    if (existing == null) {
      int capped = Math.min(quantity, maxPerCustomer);
      items.put(
          product.id(),
          new CartItem(
              product.id(), product.name(), product.category(), product.currentPrice(), capped));
    } else {
      int capped = Math.min(existing.quantity() + quantity, maxPerCustomer);
      existing.setQuantity(capped);
    }
    version++;
  }

  public void updateQuantity(String productId, int quantity) {
    requireActive();
    if (quantity <= 0) {
      removeItem(productId);
      return;
    }
    CartItem item = items.get(productId);
    if (item == null) {
      throw new IllegalArgumentException("product not in cart: " + productId);
    }
    item.setQuantity(Math.min(quantity, maxPerCustomer));
    version++;
  }

  public void removeItem(String productId) {
    requireActive();
    if (items.remove(productId) != null) {
      version++;
    }
  }

  public void applyCoupon(String code) {
    requireActive();
    if (appliedCoupons.add(code)) {
      version++;
    }
  }

  public boolean hasCoupon(String code) {
    return appliedCoupons.contains(code);
  }

  public Optional<CartItem> item(String productId) {
    return Optional.ofNullable(items.get(productId));
  }

  public Collection<CartItem> items() {
    return List.copyOf(items.values());
  }

  public boolean isEmpty() {
    return items.isEmpty();
  }

  public Money subtotal() {
    return items.values().stream().map(CartItem::lineTotal).reduce(Money.zero(), Money::plus);
  }

  public void markMerged() {
    status = CartStatus.MERGED;
    version++;
  }

  public void markConverted() {
    status = CartStatus.CONVERTED;
    version++;
  }

  private void requireActive() {
    if (status != CartStatus.ACTIVE) {
      throw new IllegalStateException("cart is not active: " + status);
    }
  }
}
