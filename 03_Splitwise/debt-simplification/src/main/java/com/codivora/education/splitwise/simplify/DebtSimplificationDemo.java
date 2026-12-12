package com.codivora.education.splitwise.simplify;

import com.codivora.education.splitwise.money.Money;
import java.util.List;
import java.util.Map;

public final class DebtSimplificationDemo {
  private static final DebtSimplifier SIMPLIFIER = new DebtSimplifier();

  private DebtSimplificationDemo() {}

  public static void main(String[] args) {
    chainCollapse();
    tripTangleCollapse();
    circularDebtCancels();
    manyToManySpanningTree();
  }

  private static void chainCollapse() {
    section("1. Net-out a chain: A owes B, B owes C -> A pays C directly");
    List<RawDebt> debts =
        List.of(
            new RawDebt("Alice", "Bob", Money.ofRupees(100)),
            new RawDebt("Bob", "Carol", Money.ofRupees(100)));
    Map<String, Money> net = SIMPLIFIER.netFrom(debts);
    print("raw debts   = 2 payments (Alice->Bob 100, Bob->Carol 100)");
    print("net balances = " + net + " (Bob nets to zero)");
    List<Transaction> result = SIMPLIFIER.simplify(net);
    printResult(result, 2);
  }

  private static void tripTangleCollapse() {
    section("2. Trip tangle: 4 payments collapse to 1");
    List<RawDebt> debts =
        List.of(
            new RawDebt("A", "B", Money.ofRupees(500)),
            new RawDebt("B", "C", Money.ofRupees(500)),
            new RawDebt("C", "D", Money.ofRupees(500)),
            new RawDebt("A", "D", Money.ofRupees(300)));
    Map<String, Money> net = SIMPLIFIER.netFrom(debts);
    print("net balances = " + net);
    print("B and C net to zero -> they drop out entirely");
    List<Transaction> result = SIMPLIFIER.simplify(net);
    printResult(result, 4);
  }

  private static void circularDebtCancels() {
    section("3. Circular debt: A->B->C->A each 100 -> everyone nets zero");
    List<RawDebt> debts =
        List.of(
            new RawDebt("A", "B", Money.ofRupees(100)),
            new RawDebt("B", "C", Money.ofRupees(100)),
            new RawDebt("C", "A", Money.ofRupees(100)));
    Map<String, Money> net = SIMPLIFIER.netFrom(debts);
    print("net balances = " + net);
    List<Transaction> result = SIMPLIFIER.simplify(net);
    print("settle-up transactions = " + result.size() + " (circular debt fully cancels)");
  }

  private static void manyToManySpanningTree() {
    section("4. Greedy heap match: 4 parties settle in <= N-1 transactions");
    Map<String, Money> net =
        Map.of(
            "P1", Money.ofRupees(-400),
            "P2", Money.ofRupees(-100),
            "P3", Money.ofRupees(300),
            "P4", Money.ofRupees(200));
    print("net balances = " + net);
    List<Transaction> result = SIMPLIFIER.simplify(net);
    result.forEach(tx -> print("  " + tx));
    print("used " + result.size() + " transactions (bound is N-1 = 3)");
    print("note: exact minimum is NP-hard (LeetCode 465); greedy is the near-optimal standard");
  }

  private static void printResult(List<Transaction> result, int before) {
    result.forEach(tx -> print("  " + tx));
    print(before + " payments -> " + result.size() + " payment(s)");
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
