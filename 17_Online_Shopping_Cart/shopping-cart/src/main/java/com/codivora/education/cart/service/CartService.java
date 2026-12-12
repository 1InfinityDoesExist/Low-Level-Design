package com.codivora.education.cart.service;

import com.codivora.education.cart.catalog.ProductCatalog;
import com.codivora.education.cart.domain.Cart;
import com.codivora.education.cart.domain.Product;
import com.codivora.education.cart.domain.Region;
import com.codivora.education.cart.exception.CartNotFoundException;
import com.codivora.education.cart.exception.OutOfStockException;
import com.codivora.education.cart.inventory.InventoryService;
import com.codivora.education.cart.pricing.PriceBreakdown;
import com.codivora.education.cart.pricing.PricingPipeline;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class CartService {
  private static final int MAX_PER_CUSTOMER = 5;

  private final ProductCatalog catalog;
  private final InventoryService inventory;
  private final PricingPipeline pipeline;
  private final ConcurrentHashMap<String, Cart> carts = new ConcurrentHashMap<>();

  public CartService(ProductCatalog catalog, InventoryService inventory, PricingPipeline pipeline) {
    this.catalog = catalog;
    this.inventory = inventory;
    this.pipeline = pipeline;
  }

  public Cart createForOwner(String ownerId, Region region) {
    Cart cart = Cart.forOwner("cart-" + UUID.randomUUID(), ownerId, region, MAX_PER_CUSTOMER);
    carts.put(cart.id(), cart);
    return cart;
  }

  public Cart createForGuest(String guestToken, Region region) {
    Cart cart = Cart.forGuest("cart-" + UUID.randomUUID(), guestToken, region, MAX_PER_CUSTOMER);
    carts.put(cart.id(), cart);
    return cart;
  }

  public Cart require(String cartId) {
    Cart cart = carts.get(cartId);
    if (cart == null) {
      throw new CartNotFoundException("unknown cart: " + cartId);
    }
    return cart;
  }

  public Cart addItem(String cartId, String productId, int quantity) {
    Cart cart = require(cartId);
    Product product = catalog.require(productId);
    if (inventory.available(productId) <= 0) {
      throw new OutOfStockException("product is out of stock: " + productId);
    }
    cart.addItem(product, quantity);
    return cart;
  }

  public Cart updateQuantity(String cartId, String productId, int quantity) {
    Cart cart = require(cartId);
    cart.updateQuantity(productId, quantity);
    return cart;
  }

  public Cart removeItem(String cartId, String productId) {
    Cart cart = require(cartId);
    cart.removeItem(productId);
    return cart;
  }

  public Cart applyCoupon(String cartId, String code) {
    Cart cart = require(cartId);
    cart.applyCoupon(code);
    return cart;
  }

  public PriceBreakdown price(String cartId) {
    return pipeline.price(require(cartId));
  }
}
