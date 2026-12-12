package com.codivora.education.cart.controller;

import com.codivora.education.cart.domain.Cart;
import com.codivora.education.cart.dto.AddItemRequest;
import com.codivora.education.cart.dto.ApplyCouponRequest;
import com.codivora.education.cart.dto.CartView;
import com.codivora.education.cart.dto.CheckoutRequest;
import com.codivora.education.cart.dto.CreateCartRequest;
import com.codivora.education.cart.dto.OrderView;
import com.codivora.education.cart.dto.UpdateQtyRequest;
import com.codivora.education.cart.order.Order;
import com.codivora.education.cart.service.CartService;
import com.codivora.education.cart.service.CheckoutService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/carts")
public class CartController {
  private final CartService cartService;
  private final CheckoutService checkoutService;

  public CartController(CartService cartService, CheckoutService checkoutService) {
    this.cartService = cartService;
    this.checkoutService = checkoutService;
  }

  @PostMapping
  public ResponseEntity<CartView> create(@Valid @RequestBody CreateCartRequest request) {
    Cart cart = cartService.createForOwner(request.ownerId(), request.region());
    return ResponseEntity.status(HttpStatus.CREATED).body(view(cart));
  }

  @GetMapping("/{cartId}")
  public CartView get(@PathVariable String cartId) {
    return view(cartService.require(cartId));
  }

  @PostMapping("/{cartId}/items")
  public CartView addItem(@PathVariable String cartId, @Valid @RequestBody AddItemRequest request) {
    return view(cartService.addItem(cartId, request.productId(), request.quantity()));
  }

  @PutMapping("/{cartId}/items/{productId}")
  public CartView updateQuantity(
      @PathVariable String cartId,
      @PathVariable String productId,
      @Valid @RequestBody UpdateQtyRequest request) {
    return view(cartService.updateQuantity(cartId, productId, request.quantity()));
  }

  @DeleteMapping("/{cartId}/items/{productId}")
  public CartView removeItem(@PathVariable String cartId, @PathVariable String productId) {
    return view(cartService.removeItem(cartId, productId));
  }

  @PostMapping("/{cartId}/coupons")
  public CartView applyCoupon(
      @PathVariable String cartId, @Valid @RequestBody ApplyCouponRequest request) {
    return view(cartService.applyCoupon(cartId, request.code()));
  }

  @PostMapping("/{cartId}/checkout")
  public OrderView checkout(
      @PathVariable String cartId, @Valid @RequestBody CheckoutRequest request) {
    Cart cart = cartService.require(cartId);
    Order order = checkoutService.checkout(cart, request.idempotencyKey());
    return OrderView.from(order);
  }

  private CartView view(Cart cart) {
    return CartView.from(cart, cartService.price(cart.id()));
  }
}
