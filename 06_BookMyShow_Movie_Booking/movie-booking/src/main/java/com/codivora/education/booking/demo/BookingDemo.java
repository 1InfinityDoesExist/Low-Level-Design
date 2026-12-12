package com.codivora.education.booking.demo;

import com.codivora.education.booking.domain.Booking;
import com.codivora.education.booking.domain.PaymentMode;
import com.codivora.education.booking.domain.SampleData;
import com.codivora.education.booking.domain.ScheduledShow;
import com.codivora.education.booking.domain.SeatStatus;
import com.codivora.education.booking.lock.InMemorySeatLock;
import com.codivora.education.booking.lock.SeatLockManager;
import com.codivora.education.booking.observer.BookingEventPublisher;
import com.codivora.education.booking.observer.NotificationObserver;
import com.codivora.education.booking.observer.SeatMapObserver;
import com.codivora.education.booking.payment.PaymentFactory;
import com.codivora.education.booking.pricing.BasePricing;
import com.codivora.education.booking.repository.BookingRepository;
import com.codivora.education.booking.repository.ShowRepository;
import com.codivora.education.booking.service.BookingService;
import com.codivora.education.booking.service.PaymentService;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

public final class BookingDemo {
  private BookingDemo() {}

  public static void main(String[] args) throws InterruptedException {
    ShowRepository shows = new ShowRepository();
    BookingRepository bookings = new BookingRepository();
    SeatLockManager lockManager = new SeatLockManager(new InMemorySeatLock());
    PaymentService payments = new PaymentService(new PaymentFactory());
    BookingEventPublisher publisher =
        new BookingEventPublisher(List.of(new SeatMapObserver(), new NotificationObserver()));
    AdjustableClock clock =
        new AdjustableClock(Instant.parse("2026-08-01T13:00:00Z"), ZoneId.of("UTC"));
    BookingService service =
        new BookingService(shows, bookings, lockManager, payments, publisher, clock, 300);

    ScheduledShow scheduled = SampleData.mumbaiDuneShow(new BasePricing());
    shows.save(scheduled);
    String showId = SampleData.SHOW_ID;

    System.out.println("=== BookMyShow LLD demo (seat lifecycle + concurrency) ===");
    System.out.println("show " + showId + " seeded with 8 ShowSeats, hold TTL = 300s\n");

    raceForSameSeat(service, showId);
    multiSeatAllOrNothing(service, shows, showId);
    idempotentHold(service, showId);
    confirmWithinTtl(service, showId);
    holdExpiryNoCharge(service, clock, showId);
    walletInsufficientFunds(service, showId);

    System.out.println("\n=== demo complete ===");
  }

  private static void raceForSameSeat(BookingService service, String showId)
      throws InterruptedException {
    System.out.println("[1] DOUBLE-BOOKING RACE: Alice and Bob both claim seat A1 at once");
    CountDownLatch start = new CountDownLatch(1);
    AtomicReference<String> aliceResult = new AtomicReference<>();
    AtomicReference<String> bobResult = new AtomicReference<>();
    Thread alice = raceThread(service, showId, "alice", "key-alice-A1", start, aliceResult);
    Thread bob = raceThread(service, showId, "bob", "key-bob-A1", start, bobResult);
    alice.start();
    bob.start();
    start.countDown();
    alice.join();
    bob.join();
    System.out.println("  alice -> " + aliceResult.get());
    System.out.println("  bob   -> " + bobResult.get());
    System.out.println("  exactly one HELD A1 (atomic conditional claim, no double-book)\n");
  }

  private static Thread raceThread(
      BookingService service,
      String showId,
      String user,
      String key,
      CountDownLatch start,
      AtomicReference<String> sink) {
    return new Thread(
        () -> {
          try {
            start.await();
            Booking booking = service.hold(showId, List.of("A1"), user, key);
            sink.set("WON hold " + booking.id() + " status=" + booking.status());
          } catch (Exception exception) {
            sink.set("LOST (" + exception.getMessage() + ")");
          }
        });
  }

  private static void multiSeatAllOrNothing(
      BookingService service, ShowRepository shows, String showId) {
    System.out.println("[2] MULTI-SEAT ALL-OR-NOTHING: Bob holds [A2,A3], Carol tries [A3,B1]");
    Booking bob = service.hold(showId, List.of("A2", "A3"), "bob", "key-bob-A2A3");
    System.out.println("  bob held " + bob.seatIds() + " amount=" + bob.amount());
    try {
      service.hold(showId, List.of("A3", "B1"), "carol", "key-carol-A3B1");
    } catch (Exception exception) {
      System.out.println("  carol rejected: " + exception.getMessage());
    }
    SeatStatus b1 = shows.findShow(showId).orElseThrow().showSeat("B1").orElseThrow().status();
    System.out.println("  B1 rolled back and still " + b1 + " (no orphan hold)\n");
  }

  private static void idempotentHold(BookingService service, String showId) {
    System.out.println("[3] IDEMPOTENT HOLD: same key replays the first booking");
    Booking first = service.hold(showId, List.of("B2"), "bob", "key-bob-B2");
    Booking replay = service.hold(showId, List.of("B2"), "bob", "key-bob-B2");
    System.out.println("  first  booking id = " + first.id());
    System.out.println("  replay booking id = " + replay.id());
    System.out.println("  same booking returned = " + first.id().equals(replay.id()) + "\n");
  }

  private static void confirmWithinTtl(BookingService service, String showId) {
    System.out.println("[4] CONFIRM WITHIN TTL: pay Bob's [A2,A3] hold by CARD");
    Booking bob = service.hold(showId, List.of("A2", "A3"), "bob", "key-bob-A2A3");
    Booking confirmed = service.confirm(bob.id(), PaymentMode.CARD);
    System.out.println(
        "  booking "
            + confirmed.id()
            + " -> "
            + confirmed.status()
            + " txn="
            + confirmed.payment().orElseThrow().txnId()
            + "\n");
  }

  private static void holdExpiryNoCharge(
      BookingService service, AdjustableClock clock, String showId) {
    System.out.println("[5] HOLD EXPIRY: Dave holds [C1], abandons cart, TTL lapses");
    Booking dave = service.hold(showId, List.of("C1"), "dave", "key-dave-C1");
    System.out.println("  dave held " + dave.seatIds() + " status=" + dave.status());
    clock.advance(Duration.ofMinutes(6));
    int released = service.sweep(showId);
    System.out.println("  sweeper released " + released + " expired hold(s)");
    try {
      service.confirm(dave.id(), PaymentMode.CARD);
    } catch (Exception exception) {
      System.out.println("  confirm rejected: " + exception.getMessage());
    }
    System.out.println(
        "  booking is EXPIRED and NO charge was made (never charge without a seat)\n");
  }

  private static void walletInsufficientFunds(BookingService service, String showId) {
    System.out.println("[6] PAYMENT DECLINED: Erin holds [B1,B3,C2] then pays by WALLET");
    Booking erin = service.hold(showId, List.of("B1", "B3", "C2"), "erin", "key-erin-wallet");
    System.out.println("  erin held " + erin.seatIds() + " amount=" + erin.amount());
    try {
      service.confirm(erin.id(), PaymentMode.WALLET);
    } catch (Exception exception) {
      System.out.println("  confirm rejected: " + exception.getMessage() + "\n");
    }
  }
}
