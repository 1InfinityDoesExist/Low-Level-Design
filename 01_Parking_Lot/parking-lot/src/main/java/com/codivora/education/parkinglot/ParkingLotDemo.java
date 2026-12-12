package com.codivora.education.parkinglot;

import com.codivora.education.parkinglot.assignment.NearestFirstAssignment;
import com.codivora.education.parkinglot.assignment.SpotAssignmentStrategy;
import com.codivora.education.parkinglot.config.LotBuilder;
import com.codivora.education.parkinglot.domain.Car;
import com.codivora.education.parkinglot.domain.CardPayment;
import com.codivora.education.parkinglot.domain.EvSpot;
import com.codivora.education.parkinglot.domain.Money;
import com.codivora.education.parkinglot.domain.ParkingFloor;
import com.codivora.education.parkinglot.domain.ParkingLot;
import com.codivora.education.parkinglot.domain.ParkingSpot;
import com.codivora.education.parkinglot.domain.Payment;
import com.codivora.education.parkinglot.domain.Receipt;
import com.codivora.education.parkinglot.domain.SpotType;
import com.codivora.education.parkinglot.domain.Ticket;
import com.codivora.education.parkinglot.domain.Truck;
import com.codivora.education.parkinglot.exception.LotFullException;
import com.codivora.education.parkinglot.factory.VehicleFactory;
import com.codivora.education.parkinglot.pricing.PricingStrategy;
import com.codivora.education.parkinglot.pricing.SlabbedPricing;
import com.codivora.education.parkinglot.pricing.WeekendSurchargePricing;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

public final class ParkingLotDemo {
  private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

  private ParkingLotDemo() {}

  public static void main(String[] args) throws InterruptedException {
    SpotAssignmentStrategy assigner = new NearestFirstAssignment();
    PricingStrategy slabbed = new SlabbedPricing(Money.ofRupees(40), Money.ofRupees(20), 2L, 15);
    ParkingLot lot = LotBuilder.smallLot(assigner, slabbed);

    parkAndPriceFlow(lot, slabbed);
    factoryAndFitRules();
    tightFitFirst();
    weekendSurchargeDrill(slabbed);
    evChargingDrill();
    lotFullDrill();
    concurrencyRaceDrill();
    idempotentUnparkDrill();
    outOfServiceDrill();
  }

  private static void parkAndPriceFlow(ParkingLot lot, PricingStrategy pricing) {
    section("1. Park -> ticket -> exit -> price -> pay (end-to-end)");
    ParkingFloor floor = lot.floors().get(0);
    Car car = new Car("KA01-CAR");
    Ticket ticket = lot.park(car);
    print(
        "parked "
            + car.plate()
            + " at spot "
            + ticket.spot().id()
            + " (nearest fitting, tight-fit-first)");
    print("board after entry -> " + floor.displayBoard().snapshot());

    Instant exit = ticket.entryTime().plus(Duration.ofHours(3));
    Receipt receipt = lot.unpark(ticket, exit);
    print("exit after 3h -> fee " + receipt.fee() + " (first 2h flat 40, then 20/h)");
    Payment payment = new CardPayment(receipt.fee(), "**** 4242");
    print(payment.pay());
    print("board after exit -> " + floor.displayBoard().snapshot());
  }

  private static void factoryAndFitRules() {
    section("2. Factory + data-driven fit rules");
    Stream.of(
            VehicleFactory.create(com.codivora.education.parkinglot.domain.VehicleType.BIKE, "B-1"),
            VehicleFactory.create(com.codivora.education.parkinglot.domain.VehicleType.CAR, "C-1"),
            VehicleFactory.create(
                com.codivora.education.parkinglot.domain.VehicleType.TRUCK, "T-1"))
        .forEach(vehicle -> print(vehicle.type() + " fits " + vehicle.requiredSpotTypes()));
  }

  private static void tightFitFirst() {
    section("3. Tight-fit-first: bike takes COMPACT, keeps LARGE free for trucks");
    ParkingLot lot =
        LotBuilder.smallLot(
            new NearestFirstAssignment(),
            new SlabbedPricing(Money.ofRupees(40), Money.ofRupees(20), 2L, 15));
    Ticket bikeTicket =
        lot.park(
            VehicleFactory.create(
                com.codivora.education.parkinglot.domain.VehicleType.BIKE, "BIKE-9"));
    print("bike parked at " + bikeTicket.spot().id() + " type " + bikeTicket.spot().type());
    print("LARGE still free = " + lot.freeCount(SpotType.LARGE));
  }

  private static void weekendSurchargeDrill(PricingStrategy base) {
    section("4. Strategy decorator: weekend surcharge stacks on base pricing");
    PricingStrategy weekend = new WeekendSurchargePricing(base, 25L, ZONE);
    ParkingLot lot = LotBuilder.smallLot(new NearestFirstAssignment(), weekend);
    Ticket ticket = lot.park(new Car("WK-CAR"));
    Instant saturdayExit = ZonedDateTime.of(2026, 1, 3, 15, 0, 0, 0, ZONE).toInstant();
    Instant saturdayEntry = saturdayExit.minus(Duration.ofHours(3));
    Ticket weekendTicket = Ticket.issueAt(ticket.vehicle(), ticket.spot(), saturdayEntry);
    print("base 3h fee    = " + base.fee(weekendTicket, saturdayExit));
    print("weekend 3h fee = " + weekend.fee(weekendTicket, saturdayExit) + " (+25%)");
  }

  private static void evChargingDrill() {
    section("5. EV drill: EVSpot.charge() extra behaviour, zero edits to park()");
    EvSpot evSpot = new EvSpot("F9-E1", 1);
    Car ev = new Car("EV-777");
    evSpot.assign(ev);
    print(evSpot.charge(ev, 12));
  }

  private static void lotFullDrill() {
    section("6. Lot full: precise per-type failure (only 2 LARGE spots exist)");
    ParkingLot lot =
        LotBuilder.smallLot(
            new NearestFirstAssignment(),
            new SlabbedPricing(Money.ofRupees(40), Money.ofRupees(20), 2L, 15));
    lot.park(new Truck("TRK-1"));
    lot.park(new Truck("TRK-2"));
    try {
      lot.park(new Truck("TRK-3"));
    } catch (LotFullException e) {
      print("caught -> " + e.getMessage());
    }
  }

  private static void concurrencyRaceDrill() throws InterruptedException {
    section("7. Concurrency corner: check-then-act race vs atomic CAS claim");
    int naiveDoubleAssigns = runNaiveRace();
    print(
        "NAIVE check-then-act -> winners on one spot = "
            + naiveDoubleAssigns
            + " (>1 means two cars, one spot)");

    ParkingSpot spot = new ParkingSpot("RACE-1", SpotType.COMPACT, 1);
    AtomicInteger winners = new AtomicInteger();
    CountDownLatch start = new CountDownLatch(1);
    Runnable claim =
        () -> {
          await(start);
          if (spot.assign(new Car("RACER"))) {
            winners.incrementAndGet();
          }
        };
    Thread a = new Thread(claim);
    Thread b = new Thread(claim);
    a.start();
    b.start();
    start.countDown();
    a.join();
    b.join();
    print("ATOMIC compareAndSet -> winners on one spot = " + winners.get() + " (exactly one)");
  }

  private static int runNaiveRace() throws InterruptedException {
    boolean[] occupied = {false};
    AtomicInteger winners = new AtomicInteger();
    CountDownLatch start = new CountDownLatch(1);
    Runnable naive =
        () -> {
          await(start);
          boolean free = !occupied[0];
          sleep(20L);
          if (free) {
            occupied[0] = true;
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

  private static void sleep(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private static void idempotentUnparkDrill() {
    section("8. Idempotent unpark: re-scan of same ticket does not double-charge");
    ParkingLot lot =
        LotBuilder.smallLot(
            new NearestFirstAssignment(),
            new SlabbedPricing(Money.ofRupees(40), Money.ofRupees(20), 2L, 15));
    Ticket ticket = lot.park(new Car("IDEM-1"));
    Instant exit = ticket.entryTime().plus(Duration.ofHours(1));
    Receipt first = lot.unpark(ticket, exit);
    Receipt second = lot.unpark(ticket, exit.plus(Duration.ofHours(5)));
    print("first scan fee  = " + first.fee());
    print("second scan fee = " + second.fee() + " (same receipt, no double charge)");
  }

  private static void outOfServiceDrill() {
    section("9. State machine: spot goes OUT_OF_SERVICE and back");
    ParkingSpot spot = new ParkingSpot("OOS-1", SpotType.COMPACT, 1);
    print("free -> takeOffline() = " + spot.takeOffline() + ", state now " + spot.state());
    print("offline -> assign()   = " + spot.assign(new Car("X")) + " (rejected while offline)");
    print("offline -> restore()  = " + spot.restore() + ", state now " + spot.state());
  }

  private static void await(CountDownLatch latch) {
    try {
      latch.await();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
