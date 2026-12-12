package com.codivora.education.ridesharing;

import com.codivora.education.ridesharing.dispatch.SequentialDispatch;
import com.codivora.education.ridesharing.domain.Driver;
import com.codivora.education.ridesharing.domain.Location;
import com.codivora.education.ridesharing.domain.Money;
import com.codivora.education.ridesharing.domain.OfferOutcome;
import com.codivora.education.ridesharing.domain.Rider;
import com.codivora.education.ridesharing.domain.Trip;
import com.codivora.education.ridesharing.geo.GeoIndex;
import com.codivora.education.ridesharing.geo.GridGeoIndex;
import com.codivora.education.ridesharing.matching.HighestRatedStrategy;
import com.codivora.education.ridesharing.matching.MatchingStrategy;
import com.codivora.education.ridesharing.matching.NearestDriverStrategy;
import com.codivora.education.ridesharing.pricing.LinearSurgePricing;
import com.codivora.education.ridesharing.pricing.SurgeCalculator;
import com.codivora.education.ridesharing.service.MatchOutcome;
import com.codivora.education.ridesharing.service.MatchingService;
import com.codivora.education.ridesharing.service.RideService;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

public final class RideMatchingDemo {
  private static final double CELL_SIZE = 0.01;
  private static final int MAX_RINGS = 5;

  private RideMatchingDemo() {}

  public static void main(String[] args) throws InterruptedException {
    gridLookupDrill();
    tripLifecycleDrill();
    offerDeclineDrill();
    ringExpansionDrill();
    noDriverDrill();
    atomicClaimDrill();
    surgePricingDrill();
    reBucketDrill();
    strategySwapDrill();
  }

  private static void gridLookupDrill() {
    section("1. Grid spatial index: nearest lookup scans a 3x3 block, not every driver");
    RideService ride = freshService(new NearestDriverStrategy());
    Driver near = onlineDriver(ride, "D-NEAR", 19.101, 72.851, 4.9, OfferOutcome.ACCEPTED);
    onlineDriver(ride, "D-ADJ", 19.108, 72.858, 4.7, OfferOutcome.ACCEPTED);
    onlineDriver(ride, "D-FAR1", 19.400, 72.851, 5.0, OfferOutcome.ACCEPTED);
    onlineDriver(ride, "D-FAR2", 18.700, 72.851, 5.0, OfferOutcome.ACCEPTED);
    Rider riya = new Rider("R-RIYA", new Location(19.100, 72.850));
    print("6 drivers online across the city; only nearby cells are scanned");
    MatchOutcome outcome = ride.requestRide(riya, new Location(19.30, 72.90));
    Trip trip = outcome.trip().orElseThrow();
    print("candidates in 3x3 block = " + outcome.candidates() + " (far drivers ignored)");
    print(
        "assigned nearest = "
            + trip.driver().id()
            + " at "
            + fmt(near.location().distanceKm(riya.location()))
            + " km");
  }

  private static void tripLifecycleDrill() {
    section("2. Trip + driver state machines: REQUESTED -> ASSIGNED -> ONGOING -> COMPLETED");
    RideService ride = freshService(new NearestDriverStrategy());
    onlineDriver(ride, "D-SAM", 19.101, 72.851, 4.8, OfferOutcome.ACCEPTED);
    Rider riya = new Rider("R-RIYA", new Location(19.100, 72.850));
    Trip trip = ride.requireRide(riya, new Location(19.130, 72.880));
    print("driver state after accept = " + trip.driver().state() + " (EN_ROUTE to pickup)");
    ride.startTrip(trip);
    print("driver state after pickup = " + trip.driver().state());
    Money fare = ride.completeTrip(trip, 22.0, 1.0);
    print(
        "trip state = "
            + trip.state()
            + ", driver state = "
            + trip.driver().state()
            + ", fare = "
            + fare);
  }

  private static void offerDeclineDrill() {
    section("3. Offer protocol: driver can decline; dispatch falls to the next candidate");
    RideService ride = freshService(new NearestDriverStrategy());
    onlineDriver(ride, "D-DECLINE", 19.1005, 72.8505, 4.9, OfferOutcome.DECLINED);
    onlineDriver(ride, "D-TIMEOUT", 19.1007, 72.8507, 4.9, OfferOutcome.TIMED_OUT);
    onlineDriver(ride, "D-ACCEPT", 19.1010, 72.8510, 4.6, OfferOutcome.ACCEPTED);
    Rider rider = new Rider("R-MEERA", new Location(19.100, 72.850));
    MatchOutcome outcome = ride.requestRide(rider, new Location(19.120, 72.870));
    outcome.attempts().forEach(a -> print("offer " + a.driverId() + " -> " + a.outcome()));
    print(
        "trip assigned to = "
            + outcome.trip().orElseThrow().driver().id()
            + " (nearest that accepted)");
  }

  private static void ringExpansionDrill() {
    section("4. Ring expansion: empty 3x3 block -> expand outward until a driver is found");
    RideService ride = freshService(new NearestDriverStrategy());
    onlineDriver(ride, "D-RING", 19.128, 72.850, 4.5, OfferOutcome.ACCEPTED);
    Rider rider = new Rider("R-ANIL", new Location(19.100, 72.850));
    print("nearest driver is ~3 km away (outside the 3x3 block)");
    MatchOutcome outcome = ride.requestRide(rider, new Location(19.140, 72.860));
    print("found via ring expansion = " + outcome.trip().orElseThrow().driver().id());
  }

  private static void noDriverDrill() {
    section("5. Edge: no driver within the search rings -> graceful failure");
    RideService ride = freshService(new NearestDriverStrategy());
    onlineDriver(ride, "D-ELSEWHERE", 19.100, 72.850, 5.0, OfferOutcome.ACCEPTED);
    Rider rider = new Rider("R-FARAWAY", new Location(28.610, 77.200));
    MatchOutcome outcome = ride.requestRide(rider, new Location(28.620, 77.220));
    print(
        "candidates found = "
            + outcome.candidates()
            + ", trip present = "
            + outcome.trip().isPresent()
            + " (told: no cars nearby)");
  }

  private static void atomicClaimDrill() throws InterruptedException {
    section("6. Concurrency: two riders, one nearest driver -> atomic claim, exactly one wins");
    int naiveDoubleAssigns = runNaiveRace();
    print(
        "NAIVE check-then-assign -> winners on one driver = "
            + naiveDoubleAssigns
            + " (>1 means double-booked)");

    RideService ride = freshService(new NearestDriverStrategy());
    onlineDriver(ride, "D-SCARCE", 19.101, 72.851, 4.9, OfferOutcome.ACCEPTED);
    Rider riya = new Rider("R-RIYA", new Location(19.100, 72.850));
    Rider meera = new Rider("R-MEERA", new Location(19.1005, 72.8505));
    AtomicInteger winners = new AtomicInteger();
    CountDownLatch start = new CountDownLatch(1);
    Function<Rider, Runnable> request =
        rider ->
            () -> {
              await(start);
              if (ride.requestRide(rider, new Location(19.20, 72.90)).trip().isPresent()) {
                winners.incrementAndGet();
              }
            };
    Thread a = new Thread(request.apply(riya));
    Thread b = new Thread(request.apply(meera));
    a.start();
    b.start();
    start.countDown();
    a.join();
    b.join();
    print(
        "ATOMIC compareAndSet claim -> winners on one driver = "
            + winners.get()
            + " (exactly one)");
  }

  private static void surgePricingDrill() {
    section("7. Surge PricingStrategy: fare = (base + perKm + perMin) x surge(demand/supply)");
    LinearSurgePricing pricing = new LinearSurgePricing(Money.ofRupees(50), 12.0, 2.0);
    SurgeCalculator surge = new SurgeCalculator(3.0);
    double distanceKm = 15.0;
    double durationMin = 30.0;
    double calm = surge.multiplier(2, 8);
    double busy = surge.multiplier(16, 4);
    print(
        "calm cell (2 req / 8 drivers) surge = x"
            + fmt(calm)
            + " -> fare "
            + pricing.quote(distanceKm, durationMin, calm));
    print(
        "busy cell (16 req / 4 drivers) surge = x"
            + fmt(busy)
            + " -> fare "
            + pricing.quote(distanceKm, durationMin, busy));
  }

  private static void reBucketDrill() {
    section("8. Location stream: re-bucket only when the cell actually changes");
    GeoIndex index = new GridGeoIndex(CELL_SIZE, MAX_RINGS);
    Driver sam = new Driver("D-SAM", new Location(19.100, 72.850), 4.8, OfferOutcome.ACCEPTED);
    sam.goOnline();
    index.add(sam);
    print("start available near (19.100, 72.850) = " + index.availableCount(sam.location()));
    index.move(sam, new Location(19.1005, 72.8505));
    print(
        "ping inside same cell -> still found nearby = "
            + (index.availableCount(new Location(19.100, 72.850)) == 1));
    index.move(sam, new Location(19.140, 72.900));
    print(
        "ping crossed cells -> old cell empty = "
            + (index.availableCount(new Location(19.100, 72.850)) == 0)
            + ", new cell has driver = "
            + (index.availableCount(new Location(19.140, 72.900)) == 1));
  }

  private static void strategySwapDrill() {
    section("9. Strategy swap: same drivers, HighestRated picks a different driver than Nearest");
    Location pickup = new Location(19.100, 72.850);
    Rider rider = new Rider("R-KAVYA", pickup);
    RideService nearest = freshService(new NearestDriverStrategy());
    onlineDriver(nearest, "D-CLOSE-4p5", 19.1005, 72.8505, 4.5, OfferOutcome.ACCEPTED);
    onlineDriver(nearest, "D-FARTHER-5p0", 19.1030, 72.8530, 5.0, OfferOutcome.ACCEPTED);
    print(
        "nearest-driver -> "
            + nearest.requireRide(rider, new Location(19.12, 72.87)).driver().id());

    RideService rated = freshService(new HighestRatedStrategy());
    onlineDriver(rated, "D-CLOSE-4p5", 19.1005, 72.8505, 4.5, OfferOutcome.ACCEPTED);
    onlineDriver(rated, "D-FARTHER-5p0", 19.1030, 72.8530, 5.0, OfferOutcome.ACCEPTED);
    print("highest-rated -> " + rated.requireRide(rider, new Location(19.12, 72.87)).driver().id());
  }

  private static int runNaiveRace() throws InterruptedException {
    boolean[] booked = {false};
    AtomicInteger winners = new AtomicInteger();
    CountDownLatch start = new CountDownLatch(1);
    Runnable naive =
        () -> {
          await(start);
          boolean free = !booked[0];
          sleep(20L);
          if (free) {
            booked[0] = true;
            winners.incrementAndGet();
          }
        };
    Thread a = new Thread(naive);
    Thread b = new Thread(naive);
    a.start();
    b.start();
    start.countDown();
    a.join();
    b.join();
    return winners.get();
  }

  private static RideService freshService(MatchingStrategy strategy) {
    GeoIndex index = new GridGeoIndex(CELL_SIZE, MAX_RINGS);
    MatchingService matching = new MatchingService(index, strategy, new SequentialDispatch());
    RideService ride =
        new RideService(matching, new LinearSurgePricing(Money.ofRupees(50), 12.0, 2.0));
    ride.addObserver(
        new com.codivora.education.ridesharing.observer.ConsoleTripObserver("rider-app"));
    ride.addObserver(
        new com.codivora.education.ridesharing.observer.ConsoleTripObserver("driver-app"));
    return ride;
  }

  private static Driver onlineDriver(
      RideService ride, String id, double lat, double lng, double rating, OfferOutcome outcome) {
    Driver driver = new Driver(id, new Location(lat, lng), rating, outcome);
    ride.matching().onlineDriver(driver);
    return driver;
  }

  private static void sleep(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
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
