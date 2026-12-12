package com.codivora.education.library;

import com.codivora.education.library.catalog.Catalog;
import com.codivora.education.library.config.LibrarySeeder;
import com.codivora.education.library.domain.BookCopy;
import com.codivora.education.library.domain.Loan;
import com.codivora.education.library.domain.Money;
import com.codivora.education.library.event.AuditListener;
import com.codivora.education.library.event.NotificationListener;
import com.codivora.education.library.event.ReturnEventPublisher;
import com.codivora.education.library.exception.IllegalCopyTransitionException;
import com.codivora.education.library.exception.LibraryException;
import com.codivora.education.library.exception.NoCopyAvailableException;
import com.codivora.education.library.fine.CappedFineStrategy;
import com.codivora.education.library.repo.LoanRepository;
import com.codivora.education.library.repo.MemberRegistry;
import com.codivora.education.library.service.LendingPolicy;
import com.codivora.education.library.service.LendingService;
import com.codivora.education.library.service.LoanFactory;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public final class LibraryDemo {
  private static final String CLEAN_CODE = "9780132350884";
  private static final String CLEAN_ARCH = "9780134494166";
  private static final String EFFECTIVE_JAVA = "9780134685991";
  private static final LocalDate BASE = LocalDate.of(2026, 1, 1);

  private LibraryDemo() {}

  public static void main(String[] args) throws InterruptedException {
    bookVsCopy();
    invertedIndexSearch();
    lateReturnFine();
    reservationHandoff();
    renewRules();
    lastCopyRace();
    lostChargesAndBlocks();
    illegalCopyTransition();
  }

  private static void bookVsCopy() {
    section("1. Book (title) vs BookCopy (item): you lend a specific copy");
    Rig rig = buildRig();
    Loan loan = rig.service().checkout("m-priya", CLEAN_CODE);
    print("Clean Code has " + rig.catalog().findByIsbn(CLEAN_CODE).copies().size() + " copies");
    print("Priya was lent copy " + loan.barcode() + " (a specific item, due " + loan.dueOn() + ")");
    printCopyStatuses(rig, CLEAN_CODE);
  }

  private static void invertedIndexSearch() {
    section("2. Search via inverted index (author/title -> books), not a scan");
    Rig rig = buildRig();
    print(
        "author 'Robert C. Martin' -> "
            + rig.catalog().searchByAuthor("Robert C. Martin").stream()
                .map(b -> b.title())
                .toList());
    print(
        "title word 'clean' -> "
            + rig.catalog().searchByTitleWord("clean").stream().map(b -> b.title()).toList());
  }

  private static void lateReturnFine() {
    section("3. Late return -> fine Strategy (capped, 2-day grace, 10/day)");
    Rig rig = buildRig();
    Loan loan = rig.service().checkout("m-priya", CLEAN_ARCH);
    print("due " + loan.dueOn() + "; returned " + BASE.plusDays(20) + " (6 days late, 2 grace)");
    var receipt = rig.service().returnLoan(loan.loanId(), BASE.plusDays(20));
    print("fine charged -> " + receipt.fine() + " (4 chargeable days x 10)");
  }

  private static void reservationHandoff() {
    section("4. Reservation FIFO + return-handoff (Observer notifies the front waiter)");
    Rig rig = buildRig();
    Loan priya = rig.service().checkout("m-priya", CLEAN_CODE);
    rig.service().checkout("m-raj", CLEAN_CODE);
    rig.service().checkout("m-anita", CLEAN_CODE);
    print(
        "all 3 copies out; Sara reserves at position "
            + rig.service().reserve("m-sara", CLEAN_CODE));
    print("Priya reserves at position " + rig.service().reserve("m-priya", CLEAN_CODE));
    print("Priya returns her copy -> handed to the front waiter, not the shelf:");
    rig.service().returnLoan(priya.loanId(), BASE.plusDays(3));
    printCopyStatuses(rig, CLEAN_CODE);
  }

  private static void renewRules() {
    section("5. Renew: allowed with no waiters, refused when someone is reserved");
    Rig rig = buildRig();
    Loan loan = rig.service().checkout("m-priya", CLEAN_ARCH);
    print("renew with no waiters -> new due " + rig.service().renew(loan.loanId()));
    rig.service().reserve("m-raj", CLEAN_ARCH);
    try {
      rig.service().renew(loan.loanId());
    } catch (LibraryException refused) {
      print(
          "renew with a waiter -> "
              + refused.getClass().getSimpleName()
              + ": "
              + refused.getMessage());
    }
  }

  private static void lastCopyRace() throws InterruptedException {
    section("6. Last-copy race: two members, one copy -> atomic claim, one winner");
    Rig rig = buildRig();
    AtomicInteger winners = new AtomicInteger();
    List<String> outcomes = Collections.synchronizedList(new java.util.ArrayList<>());
    CountDownLatch start = new CountDownLatch(1);
    Runnable priya = racer(rig, "m-priya", outcomes, winners, start);
    Runnable raj = racer(rig, "m-raj", outcomes, winners, start);
    Thread a = new Thread(priya);
    Thread b = new Thread(raj);
    a.start();
    b.start();
    start.countDown();
    a.join();
    b.join();
    print("winners on the single Effective Java copy = " + winners.get() + " (exactly one)");
    print("outcomes -> " + outcomes);
  }

  private static void lostChargesAndBlocks() {
    section("7. Lost copy -> copy LOST + replacement charge -> member then blocked");
    Rig rig = buildRig();
    Loan loan = rig.service().checkout("m-priya", EFFECTIVE_JAVA);
    print("marking " + loan.barcode() + " lost -> charge " + rig.service().markLost(loan.loanId()));
    printCopyStatuses(rig, EFFECTIVE_JAVA);
    try {
      rig.service().checkout("m-priya", CLEAN_CODE);
    } catch (LibraryException blocked) {
      print(
          "Priya tries to borrow again -> "
              + blocked.getClass().getSimpleName()
              + ": "
              + blocked.getMessage());
    }
  }

  private static void illegalCopyTransition() {
    section("8. Copy state machine guards illegal transitions");
    Rig rig = buildRig();
    BookCopy available = rig.catalog().findByIsbn(CLEAN_CODE).copies().get(0);
    try {
      available.holdForReservation();
    } catch (IllegalCopyTransitionException blocked) {
      print("hold an AVAILABLE copy for reservation -> " + blocked.getMessage());
    }
  }

  private static Runnable racer(
      Rig rig,
      String memberId,
      List<String> outcomes,
      AtomicInteger winners,
      CountDownLatch start) {
    return () -> {
      await(start);
      try {
        Loan loan = rig.service().checkout(memberId, EFFECTIVE_JAVA);
        winners.incrementAndGet();
        outcomes.add(memberId + " won copy " + loan.barcode());
      } catch (NoCopyAvailableException soldOut) {
        int position = rig.service().reserve(memberId, EFFECTIVE_JAVA);
        outcomes.add(memberId + " lost -> reserved at position " + position);
      }
    };
  }

  private static void printCopyStatuses(Rig rig, String isbn) {
    rig.catalog()
        .findByIsbn(isbn)
        .copies()
        .forEach(copy -> print("  " + copy.barcode() + " -> " + copy.status()));
  }

  private static Rig buildRig() {
    Catalog catalog = new Catalog();
    MemberRegistry members = new MemberRegistry();
    LoanRepository loans = new LoanRepository();
    LibrarySeeder.seed(catalog, members);
    ReturnEventPublisher publisher =
        new ReturnEventPublisher(List.of(new NotificationListener(), new AuditListener()));
    LendingService service =
        new LendingService(
            catalog,
            members,
            loans,
            new LoanFactory(),
            new CappedFineStrategy(10L, 2L, 500L),
            publisher,
            new LendingPolicy(14, 2, Money.rupees(1500)),
            Clock.fixed(BASE.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC));
    return new Rig(service, catalog, members, loans);
  }

  private static void await(CountDownLatch latch) {
    try {
      latch.await();
    } catch (InterruptedException interrupted) {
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

  private record Rig(
      LendingService service, Catalog catalog, MemberRegistry members, LoanRepository loans) {}
}
