package com.codivora.education.fooddelivery;

import com.codivora.education.fooddelivery.assignment.HybridStrategy;
import com.codivora.education.fooddelivery.assignment.NearestFirstStrategy;
import com.codivora.education.fooddelivery.assignment.RatingWeightedStrategy;
import com.codivora.education.fooddelivery.domain.Cart;
import com.codivora.education.fooddelivery.domain.Customer;
import com.codivora.education.fooddelivery.domain.DeliveryAgent;
import com.codivora.education.fooddelivery.domain.Location;
import com.codivora.education.fooddelivery.domain.MenuItem;
import com.codivora.education.fooddelivery.domain.Money;
import com.codivora.education.fooddelivery.domain.Order;
import com.codivora.education.fooddelivery.domain.OrderState;
import com.codivora.education.fooddelivery.domain.Restaurant;
import com.codivora.education.fooddelivery.exception.ItemUnavailableException;
import com.codivora.education.fooddelivery.exception.NoAgentAvailableException;
import com.codivora.education.fooddelivery.geo.GridGeoIndex;
import com.codivora.education.fooddelivery.observer.ConsoleOrderObserver;
import com.codivora.education.fooddelivery.pricing.Bill;
import com.codivora.education.fooddelivery.pricing.CompositePricing;
import com.codivora.education.fooddelivery.service.AssignmentService;
import com.codivora.education.fooddelivery.service.DeliveryService;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public final class FoodDeliveryDemo {
  private static final Location LUIGIS = new Location(19.100, 72.850);
  private static final Location PRIYA = new Location(19.130, 72.880);

  private FoodDeliveryDemo() {}

  public static void main(String[] args) throws InterruptedException {
    happyPathDrill();
    illegalTransitionDrill();
    acceptCancelRaceDrill();
    itemUnavailableDrill();
    restaurantClosedDrill();
    noAgentDrill();
    strategySwapDrill();
    doubleBookRaceDrill();
    cancelAfterPickupDrill();
    auditLogDrill();
  }

  private static void happyPathDrill() {
    section("1. Happy path: full lifecycle PLACED -> ... -> DELIVERED with a composed bill");
    DeliveryService svc = freshService();
    seedRestaurant(svc);
    svc.onlineAgent(agent("a1", "Ravi", new Location(19.101, 72.851), 4.8));
    Order order = placePizza(svc, "priya");
    svc.accept(order.id());
    svc.startPreparing(order.id());
    DeliveryAgent agent = svc.assignAgent(order.id());
    svc.markReady(order.id());
    svc.pickup(order.id());
    svc.startDelivery(order.id());
    double distanceKm = LUIGIS.distanceKm(PRIYA);
    Bill bill = svc.deliver(order.id(), distanceKm, 1.0);
    print("delivered by " + agent.name() + " over " + fmt(distanceKm) + " km");
    print(
        "bill = items "
            + bill.itemsTotal()
            + " + delivery "
            + bill.deliveryFee()
            + " + tax "
            + bill.tax()
            + " = "
            + bill.total());
  }

  private static void illegalTransitionDrill() {
    section("2. Illegal jump rejected by the Order (transitions are data, enforced in one place)");
    DeliveryService svc = freshService();
    seedRestaurant(svc);
    Order order = placePizza(svc, "priya");
    print("state = " + order.state());
    print("PLACED -> DELIVERED allowed? " + order.transitionTo(OrderState.DELIVERED, "hacker"));
    print("PLACED -> PREPARING allowed? " + order.transitionTo(OrderState.PREPARING, "hacker"));
    print("PLACED -> CONFIRMED allowed? " + order.transitionTo(OrderState.CONFIRMED, "restaurant"));
    print("state now = " + order.state() + " (only the legal move succeeded)");
  }

  private static void acceptCancelRaceDrill() throws InterruptedException {
    section("3. Concurrency: restaurant rejects while user cancels -> CAS picks one winner");
    DeliveryService svc = freshService();
    seedRestaurant(svc);
    Order order = placePizza(svc, "priya");
    CountDownLatch start = new CountDownLatch(1);
    boolean[] rejected = {false};
    boolean[] cancelled = {false};
    Thread restaurant =
        new Thread(
            () -> {
              await(start);
              rejected[0] = order.transitionTo(OrderState.REJECTED, "restaurant");
            });
    Thread customer =
        new Thread(
            () -> {
              await(start);
              cancelled[0] = order.transitionTo(OrderState.CANCELLED, "customer");
            });
    restaurant.start();
    customer.start();
    start.countDown();
    restaurant.join();
    customer.join();
    print(
        "reject won = "
            + rejected[0]
            + ", cancel won = "
            + cancelled[0]
            + " (exactly one is true - both are terminal moves out of PLACED)");
    print("final state = " + order.state() + "; the loser gets false and must react, not retry");
  }

  private static void itemUnavailableDrill() {
    section("4. Item out of stock between cart and placement -> precise failure");
    DeliveryService svc = freshService();
    Restaurant luigis = seedRestaurant(svc);
    Customer priya = new Customer("priya", "Priya", PRIYA);
    Cart cart = svc.newCart(priya, "r1");
    cart.addItem("m1", 2);
    luigis.item("m1").orElseThrow().setAvailable(false);
    try {
      svc.placeOrder(cart);
    } catch (ItemUnavailableException e) {
      print("placeOrder rejected -> " + e.items() + " (cart is a wishlist, order is a contract)");
    }
  }

  private static void restaurantClosedDrill() {
    section("5. Restaurant closed -> order refused up front");
    DeliveryService svc = freshService();
    Restaurant luigis = seedRestaurant(svc);
    luigis.setOpen(false);
    Customer priya = new Customer("priya", "Priya", PRIYA);
    Cart cart = svc.newCart(priya, "r1");
    cart.addItem("m1", 1);
    try {
      svc.placeOrder(cart);
    } catch (IllegalStateException e) {
      print("placeOrder rejected -> " + e.getMessage());
    }
  }

  private static void noAgentDrill() {
    section("6. No delivery agent online -> assignment fails gracefully");
    DeliveryService svc = freshService();
    seedRestaurant(svc);
    Order order = placePizza(svc, "priya");
    svc.accept(order.id());
    svc.startPreparing(order.id());
    try {
      svc.assignAgent(order.id());
    } catch (NoAgentAvailableException e) {
      print("assignAgent -> " + e.getMessage() + " (order stays PREPARING, retry/expand radius)");
    }
  }

  private static void strategySwapDrill() {
    section("7. AssignmentStrategy swap: nearest vs rating vs hybrid rank candidates differently");
    DeliveryAgent near = agent("near", "Near-4.2", new Location(19.1005, 72.8505), 4.2);
    DeliveryAgent rated = agent("rated", "Far-5.0", new Location(19.1040, 72.8540), 5.0);
    near.goOnline();
    rated.goOnline();
    List<DeliveryAgent> candidates = List.of(near, rated);
    print(
        "nearest-first  top = "
            + new NearestFirstStrategy().rank(LUIGIS, candidates).get(0).name());
    print(
        "rating-weighted top = "
            + new RatingWeightedStrategy().rank(LUIGIS, candidates).get(0).name());
    print(
        "hybrid-score   top = "
            + new HybridStrategy(1.0, 1.0, 0.5).rank(LUIGIS, candidates).get(0).name());
  }

  private static void doubleBookRaceDrill() throws InterruptedException {
    section("8. Two orders, one agent: atomic claim (compareAndSet) prevents double-booking");
    DeliveryService svc = freshService();
    seedRestaurant(svc);
    svc.onlineAgent(agent("solo", "OnlyAgent", new Location(19.101, 72.851), 4.7));
    Order a = placePizza(svc, "priya");
    Order b = placePizza(svc, "rahul");
    List.of(a, b)
        .forEach(
            order -> {
              svc.accept(order.id());
              svc.startPreparing(order.id());
            });
    CountDownLatch start = new CountDownLatch(1);
    AtomicInteger assigned = new AtomicInteger();
    AtomicInteger denied = new AtomicInteger();
    Thread ta = claimThread(svc, a.id(), start, assigned, denied);
    Thread tb = claimThread(svc, b.id(), start, assigned, denied);
    ta.start();
    tb.start();
    start.countDown();
    ta.join();
    tb.join();
    print("orders that got the agent = " + assigned.get() + " (exactly one)");
    print("orders told no-agent      = " + denied.get() + " (loser re-queues)");
  }

  private static void cancelAfterPickupDrill() {
    section("9. Cancel after pickup is illegal by the map (the food is on a bike)");
    DeliveryService svc = freshService();
    seedRestaurant(svc);
    svc.onlineAgent(agent("a1", "Ravi", new Location(19.101, 72.851), 4.8));
    Order order = placePizza(svc, "priya");
    svc.accept(order.id());
    svc.startPreparing(order.id());
    svc.assignAgent(order.id());
    svc.markReady(order.id());
    svc.pickup(order.id());
    print("state = " + order.state());
    print(
        "PICKED_UP -> CANCELLED allowed? "
            + order.transitionTo(OrderState.CANCELLED, "customer")
            + " (API returns a clean 'too late', not a 500)");
  }

  private static void auditLogDrill() {
    section("10. Transition audit log: every move records actor + time (dispute evidence)");
    DeliveryService svc = freshService();
    seedRestaurant(svc);
    svc.onlineAgent(agent("a1", "Ravi", new Location(19.101, 72.851), 4.8));
    Order order = placePizza(svc, "priya");
    svc.accept(order.id());
    svc.startPreparing(order.id());
    svc.assignAgent(order.id());
    svc.markReady(order.id());
    svc.pickup(order.id());
    svc.startDelivery(order.id());
    svc.deliver(order.id(), LUIGIS.distanceKm(PRIYA), 1.0);
    order
        .history()
        .forEach(record -> print(record.from() + " -> " + record.to() + " by " + record.actor()));
  }

  private static Thread claimThread(
      DeliveryService svc,
      String orderId,
      CountDownLatch start,
      AtomicInteger assigned,
      AtomicInteger denied) {
    return new Thread(
        () -> {
          await(start);
          try {
            svc.assignAgent(orderId);
            assigned.incrementAndGet();
          } catch (NoAgentAvailableException e) {
            denied.incrementAndGet();
          }
        });
  }

  private static DeliveryService freshService() {
    AssignmentService assignment =
        new AssignmentService(new GridGeoIndex(0.01, 5), new HybridStrategy(1.0, 1.0, 0.5));
    DeliveryService svc = new DeliveryService(assignment, new CompositePricing(20.0, 5.0));
    svc.addObserver(new ConsoleOrderObserver("customer-app"));
    return svc;
  }

  private static Restaurant seedRestaurant(DeliveryService svc) {
    Restaurant luigis =
        new Restaurant("r1", "Luigi's Pizza", LUIGIS)
            .addItem(new MenuItem("m1", "Margherita", Money.ofRupees(200)))
            .addItem(new MenuItem("m2", "Pepperoni", Money.ofRupees(260)))
            .addItem(new MenuItem("m3", "Garlic Bread", Money.ofRupees(120)));
    svc.registerRestaurant(luigis);
    return luigis;
  }

  private static Order placePizza(DeliveryService svc, String customerId) {
    Customer customer = new Customer(customerId, customerId, PRIYA);
    Cart cart = svc.newCart(customer, "r1");
    cart.addItem("m1", 2);
    cart.addItem("m3", 1);
    return svc.placeOrder(cart);
  }

  private static DeliveryAgent agent(String id, String name, Location location, double rating) {
    return new DeliveryAgent(id, name, location, rating);
  }

  private static void await(CountDownLatch latch) {
    try {
      latch.await();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private static String fmt(double value) {
    return String.format("%.2f", value);
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
