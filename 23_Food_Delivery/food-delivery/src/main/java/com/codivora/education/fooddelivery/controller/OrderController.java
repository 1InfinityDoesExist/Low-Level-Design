package com.codivora.education.fooddelivery.controller;

import com.codivora.education.fooddelivery.domain.Cart;
import com.codivora.education.fooddelivery.domain.Customer;
import com.codivora.education.fooddelivery.domain.Location;
import com.codivora.education.fooddelivery.domain.MenuItem;
import com.codivora.education.fooddelivery.dto.DeliverRequest;
import com.codivora.education.fooddelivery.dto.OrderResponse;
import com.codivora.education.fooddelivery.dto.PlaceOrderRequest;
import com.codivora.education.fooddelivery.service.DeliveryService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderController {
  private final DeliveryService service;

  public OrderController(DeliveryService service) {
    this.service = service;
  }

  @PostMapping("/orders")
  public ResponseEntity<OrderResponse> place(@Valid @RequestBody PlaceOrderRequest request) {
    Customer customer =
        new Customer(
            request.customerId(),
            request.customerName(),
            new Location(request.customerLat(), request.customerLng()));
    Cart cart = service.newCart(customer, request.restaurantId());
    request.items().forEach(line -> cart.addItem(line.itemId(), line.quantity()));
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(OrderResponse.from(service.placeOrder(cart)));
  }

  @GetMapping("/orders/{id}")
  public OrderResponse track(@PathVariable String id) {
    return OrderResponse.from(service.track(id));
  }

  @PostMapping("/orders/{id}/accept")
  public OrderResponse accept(@PathVariable String id) {
    return OrderResponse.from(service.accept(id));
  }

  @PostMapping("/orders/{id}/reject")
  public OrderResponse reject(@PathVariable String id) {
    return OrderResponse.from(service.reject(id));
  }

  @PostMapping("/orders/{id}/prepare")
  public OrderResponse prepare(@PathVariable String id) {
    return OrderResponse.from(service.startPreparing(id));
  }

  @PostMapping("/orders/{id}/ready")
  public OrderResponse ready(@PathVariable String id) {
    return OrderResponse.from(service.markReady(id));
  }

  @PostMapping("/orders/{id}/assign")
  public OrderResponse assign(@PathVariable String id) {
    service.assignAgent(id);
    return OrderResponse.from(service.track(id));
  }

  @PostMapping("/orders/{id}/pickup")
  public OrderResponse pickup(@PathVariable String id) {
    return OrderResponse.from(service.pickup(id));
  }

  @PostMapping("/orders/{id}/out-for-delivery")
  public OrderResponse outForDelivery(@PathVariable String id) {
    return OrderResponse.from(service.startDelivery(id));
  }

  @PostMapping("/orders/{id}/deliver")
  public OrderResponse deliver(@PathVariable String id, @RequestBody DeliverRequest request) {
    service.deliver(id, request.distanceKm(), request.surgeMultiplier());
    return OrderResponse.from(service.track(id));
  }

  @PostMapping("/orders/{id}/cancel")
  public OrderResponse cancel(@PathVariable String id, @RequestParam String actor) {
    return OrderResponse.from(service.cancel(id, actor));
  }

  @PostMapping("/restaurants/{restaurantId}/items/{itemId}/availability")
  public Map<String, Object> toggle(
      @PathVariable String restaurantId,
      @PathVariable String itemId,
      @RequestParam boolean available) {
    MenuItem item =
        service
            .restaurant(restaurantId)
            .item(itemId)
            .orElseThrow(() -> new IllegalArgumentException("no item " + itemId));
    item.setAvailable(available);
    return Map.of("itemId", itemId, "name", item.name(), "available", available);
  }
}
