package com.codivora.education.auction;

import com.codivora.education.auction.domain.Auction;
import com.codivora.education.auction.domain.AuctionStatus;
import com.codivora.education.auction.domain.Bid;
import com.codivora.education.auction.domain.Bidder;
import com.codivora.education.auction.domain.Money;
import com.codivora.education.auction.observer.ConsoleAuctionListener;
import com.codivora.education.auction.service.AuctionService;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.function.BooleanSupplier;
import java.util.stream.IntStream;

public final class AuctionDemo {
  private static final Bidder ALICE = new Bidder("alice", "Alice");
  private static final Bidder BOB = new Bidder("bob", "Bob");
  private static final Bidder CARA = new Bidder("cara", "Cara");

  private AuctionDemo() {}

  public static void main(String[] args) throws InterruptedException {
    AuctionService service = new AuctionService();
    basicBiddingDrill(service);
    rejectionDrill(service);
    concurrencyDrill(service);
    lostUpdateDrill(service);
    timedCloseDrill(service);
    reserveDrill(service);
    antiSnipeDrill(service);
    buyNowDrill(service);
    proxyDuelDrill(service);
    service.shutdown();
  }

  private static void basicBiddingDrill(AuctionService service) {
    section("1. English auction: bids ascend, highest tracked, outbid alerts fire (Observer)");
    Auction auction =
        service.createAuction(
            "Vintage Watch", "seller", Money.ofRupees(100), Money.ofRupees(10), farFuture());
    auction.addListener(new ConsoleAuctionListener());
    service.placeBid(auction.id(), ALICE, Money.ofRupees(110));
    service.placeBid(auction.id(), BOB, Money.ofRupees(150));
    service.placeBid(auction.id(), CARA, Money.ofRupees(200));
    print(
        "highest now = "
            + auction.highest().amount()
            + " by "
            + auction.highest().bidder().name()
            + ", bids in history = "
            + auction.history().size());
  }

  private static void rejectionDrill(AuctionService service) {
    section("2. Validation: too-low, seller self-bid, and late bid are all rejected");
    Auction auction =
        service.createAuction(
            "Rare Coin", "seller", Money.ofRupees(100), Money.ofRupees(10), farFuture());
    service.placeBid(auction.id(), ALICE, Money.ofRupees(150));
    print("bid 155 (needs 150+10) -> " + service.placeBid(auction.id(), BOB, Money.ofRupees(155)));
    print(
        "seller bids on own item  -> "
            + auction.placeBid(new Bidder("seller", "Seller"), Money.ofRupees(300)));
    Instant afterClose = auction.endTime().plus(Duration.ofSeconds(1));
    print("bid after endTime        -> " + auction.placeBid(BOB, Money.ofRupees(400), afterClose));
    print(
        "highest still = "
            + auction.highest().amount()
            + " by "
            + auction.highest().bidder().name());
  }

  private static void concurrencyDrill(AuctionService service) throws InterruptedException {
    section("3. Concurrency: 200 threads bid at once -> one highest, monotonic history");
    Auction auction =
        service.createAuction(
            "Signed Jersey", "seller", Money.ofRupees(100), Money.ofRupees(1), farFuture());
    int threads = 200;
    CountDownLatch start = new CountDownLatch(1);
    CountDownLatch done = new CountDownLatch(threads);
    for (int i = 1; i <= threads; i++) {
      Money amount = Money.ofRupees(100 + i);
      Bidder bidder = new Bidder("b" + i, "Bidder-" + i);
      new Thread(
              () -> {
                await(start);
                service.placeBid(auction.id(), bidder, amount);
                done.countDown();
              })
          .start();
    }
    start.countDown();
    await(done);
    print("final highest = " + auction.highest().amount() + " (expected max 300)");
    print(
        "accepted bids = "
            + auction.history().size()
            + ", history strictly increasing = "
            + isMonotonic(auction.history()));
  }

  private static void lostUpdateDrill(AuctionService service) throws InterruptedException {
    section("4. Lost-update killed: two simultaneous bids 120 vs 150 converge to 150");
    Auction auction =
        service.createAuction(
            "Antique Vase", "seller", Money.ofRupees(100), Money.ofRupees(1), farFuture());
    CountDownLatch start = new CountDownLatch(1);
    CountDownLatch done = new CountDownLatch(2);
    Runnable lowBid =
        () -> {
          await(start);
          service.placeBid(auction.id(), ALICE, Money.ofRupees(120));
          done.countDown();
        };
    Runnable highBid =
        () -> {
          await(start);
          service.placeBid(auction.id(), BOB, Money.ofRupees(150));
          done.countDown();
        };
    new Thread(lowBid).start();
    new Thread(highBid).start();
    start.countDown();
    await(done);
    print(
        "final highest = "
            + auction.highest().amount()
            + " by "
            + auction.highest().bidder().name()
            + " (150 always wins, never overwritten by 120)");
  }

  private static void timedCloseDrill(AuctionService service) {
    section("5. Timed auto-close: scheduler fires close() at endTime, winner declared");
    Auction auction =
        service.createAuction(
            "Concert Ticket",
            "seller",
            Money.ofRupees(100),
            Money.ofRupees(10),
            Instant.now().plus(Duration.ofMillis(400)));
    auction.addListener(new ConsoleAuctionListener());
    service.placeBid(auction.id(), ALICE, Money.ofRupees(120));
    service.placeBid(auction.id(), BOB, Money.ofRupees(160));
    awaitUntil(() -> auction.status() != AuctionStatus.ACTIVE, 3000);
    sleep(50);
    print(
        "status = "
            + auction.status()
            + ", winner = "
            + auction.winner().map(Bidder::name).orElse("none"));
  }

  private static void reserveDrill(AuctionService service) {
    section("6. Reserve price: highest below the secret floor closes UNSOLD");
    Auction auction =
        service.createAuction(
            "Oil Painting", "seller", Money.ofRupees(100), Money.ofRupees(10), farFuture());
    auction.setReservePrice(Money.ofRupees(500));
    auction.addListener(new ConsoleAuctionListener());
    service.placeBid(auction.id(), ALICE, Money.ofRupees(150));
    service.placeBid(auction.id(), BOB, Money.ofRupees(300));
    service.closeNow(auction.id());
    print(
        "highest = " + auction.highest().amount() + " < reserve 500 -> status " + auction.status());
  }

  private static void antiSnipeDrill(AuctionService service) {
    section("7. Anti-sniping: a bid in the final window pushes endTime out (capped)");
    Instant endTime = Instant.now().plus(Duration.ofSeconds(3));
    Auction auction =
        service.createAuction(
            "Comic Book", "seller", Money.ofRupees(100), Money.ofRupees(10), endTime);
    auction.enableAntiSnipe(Duration.ofSeconds(3), endTime.plus(Duration.ofSeconds(30)));
    Instant snipeTime = endTime.minus(Duration.ofSeconds(1));
    Instant before = auction.endTime();
    service.placeBid(auction.id(), ALICE, Money.ofRupees(120), snipeTime);
    long extendedMs = Duration.between(before, auction.endTime()).toMillis();
    print("snipe within final window extended endTime by " + extendedMs + " ms");
    service.closeNow(auction.id());
  }

  private static void buyNowDrill(AuctionService service) {
    section("8. Buy-now: closes through the same atomic gate, racing bid loses");
    Auction auction =
        service.createAuction(
            "Gaming Console", "seller", Money.ofRupees(100), Money.ofRupees(10), farFuture());
    auction.setBuyNowPrice(Money.ofRupees(1000));
    auction.addListener(new ConsoleAuctionListener());
    print("Alice buy-now -> bought = " + service.buyNow(auction.id(), ALICE));
    print("Bob bids after buy-now -> " + service.placeBid(auction.id(), BOB, Money.ofRupees(200)));
    print(
        "status = "
            + auction.status()
            + ", winner = "
            + auction.winner().map(Bidder::name).orElse("none"));
  }

  private static void proxyDuelDrill(AuctionService service) {
    section("9. Proxy bidding: two auto-bidders duel through the same gate (max 500 vs 400)");
    Auction auction =
        service.createAuction(
            "Guitar", "seller", Money.ofRupees(100), Money.ofRupees(10), farFuture());
    service.registerProxy(auction.id(), ALICE, Money.ofRupees(500));
    service.registerProxy(auction.id(), BOB, Money.ofRupees(400));
    print(
        "duel resolved: highest = "
            + auction.highest().amount()
            + " by "
            + auction.highest().bidder().name()
            + " (loser max 400 + increment 10)");
    print("auto-bids recorded in history = " + auction.history().size());
  }

  private static boolean isMonotonic(List<Bid> history) {
    return IntStream.range(1, history.size())
        .allMatch(i -> history.get(i).amount().isGreaterThan(history.get(i - 1).amount()));
  }

  private static Instant farFuture() {
    return Instant.now().plus(Duration.ofHours(1));
  }

  private static void awaitUntil(BooleanSupplier condition, long timeoutMillis) {
    long deadline = System.currentTimeMillis() + timeoutMillis;
    while (System.currentTimeMillis() < deadline) {
      if (condition.getAsBoolean()) {
        return;
      }
      sleep(5);
    }
  }

  private static void await(CountDownLatch latch) {
    try {
      latch.await();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private static void sleep(long millis) {
    try {
      Thread.sleep(millis);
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
