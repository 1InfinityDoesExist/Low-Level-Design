package com.codivora.education.hotel;

import com.codivora.education.hotel.availability.InMemoryAvailabilityStore;
import com.codivora.education.hotel.cancellation.FreeCancellationWindow;
import com.codivora.education.hotel.domain.Booking;
import com.codivora.education.hotel.domain.DateRange;
import com.codivora.education.hotel.domain.Money;
import com.codivora.education.hotel.domain.RoomType;
import com.codivora.education.hotel.exception.NoAvailabilityException;
import com.codivora.education.hotel.observer.ConfirmationNotifier;
import com.codivora.education.hotel.pricing.SeasonalWeekendPricing;
import com.codivora.education.hotel.service.HotelService;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public final class HotelDemo {
  private static final LocalDate AUG12 = LocalDate.of(2026, 8, 12);
  private static final LocalDate AUG14 = LocalDate.of(2026, 8, 14);
  private static final LocalDate AUG15 = LocalDate.of(2026, 8, 15);
  private static final LocalDate AUG18 = LocalDate.of(2026, 8, 18);
  private static final LocalDate AUG16 = LocalDate.of(2026, 8, 16);
  private static final Instant BASE_NOW = Instant.parse("2026-07-01T00:00:00Z");

  private HotelDemo() {}

  public static void main(String[] args) throws InterruptedException {
    halfOpenOverlapDrill();
    perNightPricingDrill();
    lastRoomRaceDrill();
    allOrNothingDrill();
    overbookingDrill();
    lifecycleAndTimeoutDrill();
    cancellationRefundDrill();
    idempotentBookingDrill();
  }

  private static void halfOpenOverlapDrill() {
    section("1. Half-open ranges: same-day turnover does not clash");
    DateRange stay = new DateRange(AUG12, AUG15);
    DateRange nextGuest = new DateRange(AUG15, AUG18);
    DateRange midStay = new DateRange(AUG14, AUG16);
    print(stay + " nights = " + stay.nights() + " -> " + stay.nightsList());
    print(
        stay
            + " vs "
            + nextGuest
            + " overlap? "
            + stay.overlaps(nextGuest)
            + " (checkout day = check-in day)");
    print(
        stay + " vs " + midStay + " overlap? " + stay.overlaps(midStay) + " (shares night Aug-14)");

    HotelService service = newServiceWithSingleDeluxe();
    service.book("Alice", "deluxe", stay, "k-a", BASE_NOW);
    service.book("Bob", "deluxe", nextGuest, "k-b", BASE_NOW);
    print("only 1 Deluxe unit, yet both touching-edge stays booked successfully");
  }

  private static void perNightPricingDrill() {
    section("2. Pricing sums per-night rates (weekend nights cost 1.2x)");
    HotelService service = newService();
    DateRange stay = new DateRange(AUG12, AUG15);
    Money quote = service.quote("deluxe", stay);
    print("Deluxe base INR 5000, stay " + stay + " nights " + stay.nights());
    print("quoted total = " + quote + " (weekday 5000 + weekend 6000 nights summed)");
  }

  private static void lastRoomRaceDrill() throws InterruptedException {
    section("3. Last room, two guests, overlapping dates -> atomic claim picks one");
    HotelService service = newServiceWithSingleDeluxe();
    DateRange stay = new DateRange(AUG12, AUG15);
    AtomicInteger winners = new AtomicInteger();
    AtomicInteger losers = new AtomicInteger();
    CountDownLatch start = new CountDownLatch(1);
    Runnable a = attempt(service, "Alice", stay, "race-a", start, winners, losers);
    Runnable b = attempt(service, "Bob", stay, "race-b", start, winners, losers);
    Thread ta = new Thread(a);
    Thread tb = new Thread(b);
    ta.start();
    tb.start();
    start.countDown();
    ta.join();
    tb.join();
    print(
        "1 unit for the range -> winners "
            + winners.get()
            + ", no-availability losers "
            + losers.get());
  }

  private static void allOrNothingDrill() {
    section("4. Multi-night booking is all-or-nothing (one sold-out night fails the stay)");
    HotelService service = newServiceWithSingleDeluxe();
    service.book("Carol", "deluxe", new DateRange(AUG14, AUG15), "hold-14", BASE_NOW);
    DateRange wholeStay = new DateRange(AUG12, AUG15);
    try {
      service.book("Dan", "deluxe", wholeStay, "dan-key", BASE_NOW);
    } catch (NoAvailabilityException e) {
      print("booking " + wholeStay + " rejected -> " + e.getMessage());
    }
    print(
        "nights 12-13 not held: free units over [Aug-12, Aug-14) = "
            + service.availableUnits("deluxe", new DateRange(AUG12, AUG14)));
  }

  private static void overbookingDrill() {
    section("5. Overbooking is a policy knob (total 2 + margin 1 = capacity 3)");
    HotelService service = newService();
    DateRange stay = new DateRange(AUG12, AUG15);
    int booked = 0;
    for (int i = 1; i <= 4; i++) {
      try {
        service.book("Guest" + i, "suiteOverbook", stay, "ob-" + i, BASE_NOW);
        booked++;
      } catch (NoAvailabilityException e) {
        print("guest " + i + " rejected -> " + e.getMessage());
      }
    }
    print("accepted bookings on a 2-unit suite with margin 1 = " + booked + " (capacity 3)");
  }

  private static void lifecycleAndTimeoutDrill() {
    section("6. Booking lifecycle + hold timeout releases inventory");
    ConfirmationNotifier notifier = new ConfirmationNotifier();
    HotelService service =
        new HotelService(
            new InMemoryAvailabilityStore(),
            new SeasonalWeekendPricing("1.2"),
            new FreeCancellationWindow(2, "50"),
            List.of(notifier));
    service.registerRoomType(new RoomType("deluxe", "Deluxe", 1, 0, Money.of(5000)));
    DateRange stay = new DateRange(AUG12, AUG15);
    Booking booking = service.book("Erin", "deluxe", stay, "life-1", BASE_NOW);
    print("after book -> status " + booking.status());
    service.confirm(booking.id());
    print(
        "after pay  -> status "
            + booking.status()
            + ", notifications sent "
            + notifier.sent().size());
    service.checkIn(booking.id());
    service.checkOut(booking.id());
    print("after stay -> status " + booking.status());

    Booking abandoned =
        service.book("Frank", "deluxe", new DateRange(AUG15, AUG18), "life-2", BASE_NOW);
    int released = service.releaseExpiredHolds(BASE_NOW.plus(Duration.ofMinutes(11)));
    print("abandoned hold " + abandoned.status() + " -> expired holds released = " + released);
  }

  private static void cancellationRefundDrill() {
    section("7. CancellationPolicy Strategy computes refund + frees inventory");
    HotelService service = newService();
    DateRange stay = new DateRange(AUG12, AUG15);
    Booking early = service.book("Gita", "deluxe", stay, "cxl-early", BASE_NOW);
    service.confirm(early.id());
    Money earlyRefund = service.cancel(early.id(), BASE_NOW);
    print("cancel 42 days before check-in -> refund " + earlyRefund + " (full, free window)");

    Booking late = service.book("Hari", "deluxe", stay, "cxl-late", BASE_NOW);
    service.confirm(late.id());
    Instant oneDayBefore = Instant.parse("2026-08-11T00:00:00Z");
    Money lateRefund = service.cancel(late.id(), oneDayBefore);
    print("cancel 1 day before check-in  -> refund " + lateRefund + " (50% penalty applied)");
  }

  private static void idempotentBookingDrill() {
    section("8. Idempotent booking: a retry with the same key books once");
    HotelService service = newService();
    DateRange stay = new DateRange(AUG12, AUG15);
    Booking first = service.book("Ivan", "deluxe", stay, "idem-key", BASE_NOW);
    Booking retry = service.book("Ivan", "deluxe", stay, "idem-key", BASE_NOW);
    print("first booking id = " + first.id());
    print("retry booking id = " + retry.id() + " (same booking, inventory taken once)");
    print("free Deluxe units left over the range = " + service.availableUnits("deluxe", stay));
  }

  private static Runnable attempt(
      HotelService service,
      String guest,
      DateRange range,
      String key,
      CountDownLatch start,
      AtomicInteger winners,
      AtomicInteger losers) {
    return () -> {
      await(start);
      try {
        service.book(guest, "deluxe", range, key, BASE_NOW);
        winners.incrementAndGet();
      } catch (NoAvailabilityException e) {
        losers.incrementAndGet();
      }
    };
  }

  private static HotelService newService() {
    HotelService service =
        new HotelService(
            new InMemoryAvailabilityStore(),
            new SeasonalWeekendPricing("1.2"),
            new FreeCancellationWindow(2, "50"),
            List.of(new ConfirmationNotifier()));
    service.registerRoomType(new RoomType("deluxe", "Deluxe", 3, 0, Money.of(5000)));
    service.registerRoomType(new RoomType("suiteOverbook", "Suite", 2, 1, Money.of(9000)));
    return service;
  }

  private static HotelService newServiceWithSingleDeluxe() {
    HotelService service =
        new HotelService(
            new InMemoryAvailabilityStore(),
            new SeasonalWeekendPricing("1.2"),
            new FreeCancellationWindow(2, "50"),
            List.of(new ConfirmationNotifier()));
    service.registerRoomType(new RoomType("deluxe", "Deluxe", 1, 0, Money.of(5000)));
    return service;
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
