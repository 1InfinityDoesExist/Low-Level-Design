package com.codivora.education.fooddelivery.service;

import com.codivora.education.fooddelivery.domain.Cart;
import com.codivora.education.fooddelivery.domain.Customer;
import com.codivora.education.fooddelivery.domain.DeliveryAgent;
import com.codivora.education.fooddelivery.domain.Order;
import com.codivora.education.fooddelivery.domain.OrderLine;
import com.codivora.education.fooddelivery.domain.OrderState;
import com.codivora.education.fooddelivery.domain.Restaurant;
import com.codivora.education.fooddelivery.exception.IllegalOrderTransitionException;
import com.codivora.education.fooddelivery.exception.ItemUnavailableException;
import com.codivora.education.fooddelivery.exception.NoAgentAvailableException;
import com.codivora.education.fooddelivery.exception.OrderNotFoundException;
import com.codivora.education.fooddelivery.observer.OrderEvent;
import com.codivora.education.fooddelivery.observer.OrderObserver;
import com.codivora.education.fooddelivery.pricing.Bill;
import com.codivora.education.fooddelivery.pricing.PricingStrategy;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class DeliveryService {
  private final AssignmentService assignmentService;
  private final PricingStrategy pricingStrategy;
  private final Map<String, Restaurant> restaurants = new ConcurrentHashMap<>();
  private final Map<String, Order> orders = new ConcurrentHashMap<>();
  private final List<OrderObserver> observers = new CopyOnWriteArrayList<>();
  private final AtomicLong sequence = new AtomicLong();

  public DeliveryService(AssignmentService assignmentService, PricingStrategy pricingStrategy) {
    this.assignmentService = assignmentService;
    this.pricingStrategy = pricingStrategy;
  }

  public void addObserver(OrderObserver observer) {
    observers.add(observer);
  }

  public void registerRestaurant(Restaurant restaurant) {
    restaurants.put(restaurant.id(), restaurant);
  }

  public void onlineAgent(DeliveryAgent agent) {
    assignmentService.onlineAgent(agent);
  }

  public Restaurant restaurant(String restaurantId) {
    Restaurant restaurant = restaurants.get(restaurantId);
    if (restaurant == null) {
      throw new IllegalArgumentException("no restaurant " + restaurantId);
    }
    return restaurant;
  }

  public Cart newCart(Customer customer, String restaurantId) {
    return new Cart(customer, restaurant(restaurantId));
  }

  public Order placeOrder(Cart cart) {
    if (cart.isEmpty()) {
      throw new IllegalArgumentException("cannot place an empty cart");
    }
    if (!cart.restaurant().isOpen()) {
      throw new IllegalStateException("restaurant " + cart.restaurant().name() + " is closed");
    }
    List<String> unavailable = cart.unavailableItems();
    if (!unavailable.isEmpty()) {
      throw new ItemUnavailableException(unavailable);
    }
    List<OrderLine> lines = cart.snapshot();
    String id = "ord-" + sequence.incrementAndGet();
    Order order = new Order(id, cart.customer().id(), cart.restaurant().id(), lines);
    orders.put(id, order);
    publish(order, "customer", "placed, items total " + order.itemsTotal());
    return order;
  }

  public Order accept(String orderId) {
    return transition(orderId, OrderState.CONFIRMED, "restaurant", "restaurant accepted");
  }

  public Order reject(String orderId) {
    return transition(orderId, OrderState.REJECTED, "restaurant", "restaurant rejected");
  }

  public Order startPreparing(String orderId) {
    return transition(orderId, OrderState.PREPARING, "restaurant", "kitchen cooking");
  }

  public Order markReady(String orderId) {
    return transition(orderId, OrderState.READY, "restaurant", "food is ready");
  }

  public DeliveryAgent assignAgent(String orderId) {
    Order order = order(orderId);
    Restaurant restaurant = restaurant(order.restaurantId());
    DeliveryAgent agent =
        assignmentService
            .assign(restaurant.location())
            .orElseThrow(() -> new NoAgentAvailableException(orderId));
    order.assignAgent(agent);
    publish(order, "system", "assigned agent " + agent.name());
    return agent;
  }

  public Order pickup(String orderId) {
    Order order = order(orderId);
    if (order.agent().isEmpty()) {
      throw new IllegalStateException("order " + orderId + " has no agent to pick it up");
    }
    return transition(orderId, OrderState.PICKED_UP, "agent", "agent picked up");
  }

  public Order startDelivery(String orderId) {
    return transition(orderId, OrderState.OUT_FOR_DELIVERY, "agent", "agent riding to customer");
  }

  public Bill deliver(String orderId, double distanceKm, double surgeMultiplier) {
    Order order = order(orderId);
    transition(orderId, OrderState.DELIVERED, "agent", "delivered to customer");
    order.agent().ifPresent(assignmentService::release);
    Bill bill = pricingStrategy.quote(order.itemsTotal(), distanceKm, surgeMultiplier);
    order.setBill(bill.total());
    publish(order, "system", "captured payment " + bill.total());
    return bill;
  }

  public Order cancel(String orderId, String actor) {
    Order order = order(orderId);
    Order result = transition(orderId, OrderState.CANCELLED, actor, actor + " cancelled");
    order.agent().ifPresent(assignmentService::release);
    return result;
  }

  public Order track(String orderId) {
    return order(orderId);
  }

  public Order order(String orderId) {
    Order order = orders.get(orderId);
    if (order == null) {
      throw new OrderNotFoundException(orderId);
    }
    return order;
  }

  private Order transition(String orderId, OrderState next, String actor, String detail) {
    Order order = order(orderId);
    OrderState from = order.state();
    if (!order.transitionTo(next, actor)) {
      throw new IllegalOrderTransitionException(orderId, from, next);
    }
    publish(order, actor, detail);
    return order;
  }

  private void publish(Order order, String actor, String detail) {
    OrderEvent event = new OrderEvent(order.id(), order.state(), actor, detail);
    observers.forEach(observer -> observer.onOrderEvent(event));
  }
}
