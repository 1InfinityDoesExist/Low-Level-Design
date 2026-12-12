package com.codivora.education.splitwise;

import com.codivora.education.splitwise.domain.Expense;
import com.codivora.education.splitwise.domain.Group;
import com.codivora.education.splitwise.money.Money;
import com.codivora.education.splitwise.observer.ActivityFeed;
import com.codivora.education.splitwise.observer.NotificationService;
import com.codivora.education.splitwise.service.ExpenseCommand;
import com.codivora.education.splitwise.service.ExpenseManager;
import com.codivora.education.splitwise.simplify.DebtSimplifier;
import com.codivora.education.splitwise.simplify.Transaction;
import com.codivora.education.splitwise.split.EqualSplit;
import com.codivora.education.splitwise.split.ExactSplit;
import com.codivora.education.splitwise.split.PercentSplit;
import com.codivora.education.splitwise.split.ShareSplit;
import com.codivora.education.splitwise.split.SplitFactory;
import com.codivora.education.splitwise.split.SplitInput;
import com.codivora.education.splitwise.split.SplitStrategy;
import com.codivora.education.splitwise.split.SplitType;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

public final class ExpenseSplittingDemo {
  private final ActivityFeed feed = new ActivityFeed();
  private final NotificationService notifications = new NotificationService();
  private final ExpenseManager manager = buildManager(feed, notifications);

  public static void main(String[] args) throws InterruptedException {
    ExpenseSplittingDemo demo = new ExpenseSplittingDemo();
    demo.pennyProblem();
    demo.payerIsParticipant();
    demo.exactPercentShare();
    demo.validationRejections();
    demo.idempotentAdd();
    demo.editReDerives();
    demo.simplifyGroup();
    demo.concurrentAddIsLockSafe();
    demo.observerFeed();
  }

  private void pennyProblem() {
    section("1. Penny problem: INR 100 EQUAL among 3 -> 34/33/33, never 33/33/33");
    Group group = manager.createGroup("Lunch", List.of("Alice", "Bob", "Carol"));
    Expense expense =
        manager.addExpense(
            group.id(),
            command(
                "k1",
                "Chai",
                "Alice",
                Money.ofRupees(100),
                SplitInput.equal(List.of("Alice", "Bob", "Carol"))));
    expense.shares().forEach((user, share) -> print(user + " owes share " + share));
    print("shares sum = " + sum(expense.shares()) + " (exactly the total, no lost paisa)");
  }

  private void payerIsParticipant() {
    section("2. Payer is a participant: A pays INR 900 for A,B,C -> own share cancels");
    Group group = manager.createGroup("Dinner", List.of("A", "B", "C"));
    manager.addExpense(
        group.id(),
        command(
            "k1", "Dinner", "A", Money.ofRupees(900), SplitInput.equal(List.of("A", "B", "C"))));
    printBalances(group.id());
    print("B owes A = " + manager.owes(group.id(), "B", "A"));
  }

  private void exactPercentShare() {
    section("3. Strategy pattern: EXACT, PERCENT, SHARE (weights) all self-validate");
    Group group = manager.createGroup("Trip", List.of("A", "B", "C"));
    Expense exact =
        manager.addExpense(
            group.id(),
            command(
                "e",
                "Cab (exact)",
                "A",
                Money.ofRupees(1000),
                SplitInput.of(
                    SplitType.EXACT, List.of("A", "B", "C"), List.of(50000L, 30000L, 20000L))));
    print("EXACT   -> " + exact.shares());
    Expense percent =
        manager.addExpense(
            group.id(),
            command(
                "p",
                "Hotel (percent)",
                "B",
                Money.ofRupees(1000),
                SplitInput.of(SplitType.PERCENT, List.of("A", "B", "C"), List.of(50L, 30L, 20L))));
    print("PERCENT -> " + percent.shares());
    Expense share =
        manager.addExpense(
            group.id(),
            command(
                "s",
                "Rent (2:1:1 shares)",
                "C",
                Money.ofRupees(1200),
                SplitInput.of(SplitType.SHARE, List.of("A", "B", "C"), List.of(2L, 1L, 1L))));
    print("SHARE   -> " + share.shares());
  }

  private void validationRejections() {
    section("4. Validation guard: splits that do not sum to the total are rejected");
    Group group = manager.createGroup("Guard", List.of("A", "B"));
    try {
      manager.addExpense(
          group.id(),
          command(
              "x",
              "bad exact",
              "A",
              Money.ofRupees(1000),
              SplitInput.of(SplitType.EXACT, List.of("A", "B"), List.of(40000L, 40000L))));
    } catch (IllegalArgumentException e) {
      print("EXACT rejected -> " + e.getMessage());
    }
    try {
      manager.addExpense(
          group.id(),
          command(
              "y",
              "bad percent",
              "A",
              Money.ofRupees(1000),
              SplitInput.of(SplitType.PERCENT, List.of("A", "B"), List.of(50L, 40L))));
    } catch (IllegalArgumentException e) {
      print("PERCENT rejected -> " + e.getMessage());
    }
  }

  private void idempotentAdd() {
    section("5. Idempotent add: a double-tap with the same key applies once");
    Group group = manager.createGroup("Retry", List.of("A", "B"));
    ExpenseCommand cmd =
        command("dup-key", "Movie", "A", Money.ofRupees(500), SplitInput.equal(List.of("A", "B")));
    Expense first = manager.addExpense(group.id(), cmd);
    Expense second = manager.addExpense(group.id(), cmd);
    print(
        "first id = "
            + first.id()
            + ", retry id = "
            + second.id()
            + " (same expense, not double-counted)");
    printBalances(group.id());
  }

  private void editReDerives() {
    section("6. Edit re-derives balances from the append-only log (event sourcing)");
    Group group = manager.createGroup("Edit", List.of("A", "B", "C"));
    Expense original =
        manager.addExpense(
            group.id(),
            command(
                "orig",
                "Dinner INR 900",
                "A",
                Money.ofRupees(900),
                SplitInput.equal(List.of("A", "B", "C"))));
    print("after INR 900 -> " + manager.balances(group.id()));
    manager.editExpense(
        group.id(),
        original.id(),
        command(
            "corrected",
            "Dinner really INR 600",
            "A",
            Money.ofRupees(600),
            SplitInput.equal(List.of("A", "B", "C"))));
    print("after edit to INR 600 -> " + manager.balances(group.id()));
  }

  private void simplifyGroup() {
    section("7. Settle-up: net + greedy heap simplifies to <= N-1 transfers");
    Group group = manager.createGroup("Goa", List.of("A", "B", "C", "D"));
    manager.addExpense(
        group.id(),
        command(
            "t1",
            "Flights",
            "A",
            Money.ofRupees(4000),
            SplitInput.equal(List.of("A", "B", "C", "D"))));
    manager.addExpense(
        group.id(),
        command(
            "t2",
            "Stay",
            "B",
            Money.ofRupees(2000),
            SplitInput.equal(List.of("A", "B", "C", "D"))));
    printBalances(group.id());
    List<Transaction> settlement = manager.simplify(group.id());
    settlement.forEach(tx -> print("settle -> " + tx));
    print("cleared everyone in " + settlement.size() + " transfer(s), bound N-1 = 3");
  }

  private void concurrentAddIsLockSafe() throws InterruptedException {
    section("8. Concurrency: naive read-modify-write loses an update; per-group lock is safe");
    print(
        "NAIVE shared counter (300 + 200 + 100 concurrently) -> "
            + runNaiveRace()
            + " (should be 600; a lower value means a lost update)");

    Group group = manager.createGroup("Race", List.of("Alice", "Bob"));
    CountDownLatch start = new CountDownLatch(1);
    Runnable dinner =
        () -> {
          await(start);
          manager.addExpense(
              group.id(),
              command(
                  "dinner",
                  "Dinner",
                  "Alice",
                  Money.ofRupees(200),
                  SplitInput.of(SplitType.EXACT, List.of("Bob"), List.of(20000L))));
        };
    Runnable cab =
        () -> {
          await(start);
          manager.addExpense(
              group.id(),
              command(
                  "cab",
                  "Cab",
                  "Alice",
                  Money.ofRupees(100),
                  SplitInput.of(SplitType.EXACT, List.of("Bob"), List.of(10000L))));
        };
    Thread t1 = new Thread(dinner);
    Thread t2 = new Thread(cab);
    t1.start();
    t2.start();
    start.countDown();
    t1.join();
    t2.join();
    print(
        "LOCKED ExpenseManager -> Bob owes Alice "
            + manager.owes(group.id(), "Bob", "Alice")
            + " (both expenses applied, correct 300)");
  }

  private void observerFeed() {
    section("9. Observer: every added expense fans out to feed + notifications");
    feed.entries().forEach(entry -> print("feed: " + entry));
    print("notifications sent = " + notifications.pushes().size());
  }

  private long runNaiveRace() throws InterruptedException {
    long[] balance = {300L};
    CountDownLatch start = new CountDownLatch(1);
    Runnable add200 = naiveAdder(balance, 200L, start);
    Runnable add100 = naiveAdder(balance, 100L, start);
    Thread a = new Thread(add200);
    Thread b = new Thread(add100);
    a.start();
    b.start();
    start.countDown();
    a.join();
    b.join();
    return balance[0];
  }

  private Runnable naiveAdder(long[] balance, long delta, CountDownLatch start) {
    return () -> {
      await(start);
      long current = balance[0];
      sleep();
      balance[0] = current + delta;
    };
  }

  private static ExpenseManager buildManager(ActivityFeed feed, NotificationService notifications) {
    List<SplitStrategy> strategies =
        List.of(new EqualSplit(), new ExactSplit(), new PercentSplit(), new ShareSplit());
    SplitFactory factory = new SplitFactory(strategies);
    return new ExpenseManager(factory, new DebtSimplifier(), List.of(feed, notifications));
  }

  private ExpenseCommand command(
      String key, String description, String paidBy, Money total, SplitInput split) {
    return new ExpenseCommand(key, description, paidBy, total, split);
  }

  private Money sum(Map<String, Money> shares) {
    return shares.values().stream().reduce(Money.zero(), Money::plus);
  }

  private void printBalances(String groupId) {
    print("net balances = " + manager.balances(groupId));
  }

  private static void await(CountDownLatch latch) {
    try {
      latch.await();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private static void sleep() {
    try {
      Thread.sleep(20L);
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
