package com.codivora.education.vendingmachine;

import com.codivora.education.vendingmachine.change.CoinChange;
import com.codivora.education.vendingmachine.change.GreedyChangeStrategy;
import com.codivora.education.vendingmachine.domain.Denomination;
import com.codivora.education.vendingmachine.domain.Money;
import com.codivora.education.vendingmachine.domain.PurchaseResult;
import com.codivora.education.vendingmachine.domain.VendingMachine;
import com.codivora.education.vendingmachine.exception.InsufficientChangeException;
import com.codivora.education.vendingmachine.exception.InsufficientFundsException;
import com.codivora.education.vendingmachine.exception.OutOfStockException;
import com.codivora.education.vendingmachine.factory.VendingMachineFactory;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class VendingMachineDemo {
  private VendingMachineDemo() {}

  public static void main(String[] args) {
    happyPurchase();
    illegalTransition();
    insufficientFunds();
    cancelRefund();
    outOfStock();
    cannotMakeChange();
    soldOutAndRestock();
    greedyVersusDp();
    inventoryFallback();
    outOfServiceOcp();
  }

  private static void happyPurchase() {
    section("1. Happy path: State machine drives one purchase (Coke A1 = ₹25)");
    VendingMachine machine = VendingMachineFactory.standardMachine();
    print("start state -> " + machine.state().name() + ", balance " + machine.balance());
    machine.insertMoney(Denomination.NOTE_20);
    print("insertMoney ₹20 -> " + machine.state().name() + ", balance " + machine.balance());
    machine.insertMoney(Denomination.COIN_10);
    print("insertMoney ₹10 -> " + machine.state().name() + ", balance " + machine.balance());
    Optional<PurchaseResult> result = machine.selectItem("A1");
    result.ifPresent(
        purchase ->
            print(
                "selectItem A1 -> dispensed "
                    + purchase.product().name()
                    + ", change "
                    + purchase.change()
                    + " as "
                    + coinNames(purchase.changeCoins())));
    print("end state -> " + machine.state().name() + ", balance " + machine.balance());
  }

  private static void illegalTransition() {
    section("2. Illegal transition: selectItem while IDLE is impossible by construction");
    VendingMachine machine = VendingMachineFactory.standardMachine();
    try {
      machine.selectItem("A1");
    } catch (IllegalStateException e) {
      print("caught -> " + e.getMessage() + " (IdleState has no meaningful selectItem)");
    }
  }

  private static void insufficientFunds() {
    section("3. Gate 1 insufficient funds: stay in HAS_MONEY, keep the money");
    VendingMachine machine = VendingMachineFactory.standardMachine();
    machine.insertMoney(Denomination.COIN_10);
    print("insertMoney ₹10 -> " + machine.state().name() + ", balance " + machine.balance());
    try {
      machine.selectItem("A1");
    } catch (InsufficientFundsException e) {
      print("caught -> " + e.getMessage());
    }
    print("state after reject -> " + machine.state().name() + " (money still collected)");
  }

  private static void cancelRefund() {
    section("4. Cancel -> refund inserted coins, back to IDLE");
    VendingMachine machine = VendingMachineFactory.standardMachine();
    machine.insertMoney(Denomination.NOTE_20);
    machine.insertMoney(Denomination.COIN_5);
    print("balance before cancel -> " + machine.balance());
    Money refunded = machine.cancel();
    print("cancel -> refunded " + refunded + ", state " + machine.state().name());
  }

  private static void outOfStock() {
    section("5. Gate 2 out of stock: buy the only Juice (B2), second buy rejected");
    VendingMachine machine = VendingMachineFactory.standardMachine();
    machine.insertMoney(Denomination.NOTE_50);
    Optional<PurchaseResult> first = machine.selectItem("B2");
    first.ifPresent(p -> print("bought " + p.product().name() + ", change " + p.change()));
    machine.insertMoney(Denomination.NOTE_50);
    try {
      machine.selectItem("B2");
    } catch (OutOfStockException e) {
      print("caught -> " + e.getMessage());
    }
    machine.cancel();
  }

  private static void cannotMakeChange() {
    section("6. Gate 3 cannot make change: refuse UP FRONT and full-refund");
    VendingMachine machine = VendingMachineFactory.noChangeMachine();
    machine.insertMoney(Denomination.NOTE_20);
    print("insert ₹20 for Chips ₹15 -> owe ₹5, bank holds only ₹20 notes");
    try {
      machine.selectItem("A1");
    } catch (InsufficientChangeException e) {
      print("caught -> " + e.getMessage() + " (item NOT dispensed, never short-change)");
    }
    print("state -> " + machine.state().name());
  }

  private static void soldOutAndRestock() {
    section("7. SOLD_OUT state after last item, restock returns to IDLE");
    VendingMachine machine = VendingMachineFactory.noChangeMachine();
    machine.loadCoins(Denomination.COIN_5, 10);
    for (int i = 0; i < 3; i++) {
      machine.insertMoney(Denomination.NOTE_20);
      machine.selectItem("A1");
    }
    print("after buying all 3 Chips -> state " + machine.state().name());
    try {
      machine.insertMoney(Denomination.NOTE_20);
    } catch (IllegalStateException e) {
      print("insertMoney while SOLD_OUT -> " + e.getMessage());
    }
    machine.restock("A1", 5);
    print("restock A1 -> state " + machine.state().name());
  }

  private static void greedyVersusDp() {
    section("8. Change-making: greedy is optimal for canonical currency, wrong otherwise");
    int[] canonical = {5, 2, 1};
    print("canonical [5,2,1] make 8 -> greedy " + CoinChange.greedy(canonical, 8).orElseThrow());
    int[] tricky = {1, 3, 4};
    List<Integer> greedy = CoinChange.greedy(tricky, 6).orElseThrow();
    List<Integer> optimal = CoinChange.minimum(tricky, 6).orElseThrow();
    print("tricky [1,3,4] make 6 -> greedy " + greedy + " (" + greedy.size() + " coins)");
    print("tricky [1,3,4] make 6 -> DP min " + optimal + " (" + optimal.size() + " optimal)");
  }

  private static void inventoryFallback() {
    section("9. Inventory fallback: greedy adapts when a denomination is missing");
    Map<Denomination, Integer> vault = new EnumMap<>(Denomination.class);
    vault.put(Denomination.COIN_2, 5);
    vault.put(Denomination.COIN_1, 5);
    Optional<List<Denomination>> change =
        new GreedyChangeStrategy().makeChange(Money.ofRupees(8), vault);
    print("owe ₹8 with no ₹5 coins -> " + coinNames(change.orElseThrow()));
  }

  private static void outOfServiceOcp() {
    section("10. OCP: OutOfServiceState is a new class, zero edits to other states");
    VendingMachine machine = VendingMachineFactory.standardMachine();
    machine.goOutOfService();
    print("state -> " + machine.state().name());
    try {
      machine.insertMoney(Denomination.COIN_10);
    } catch (IllegalStateException e) {
      print("insertMoney while OUT_OF_SERVICE -> " + e.getMessage());
    }
    machine.restore();
    print("restore -> state " + machine.state().name());
  }

  private static List<String> coinNames(List<Denomination> coins) {
    return coins.stream().map(Denomination::name).toList();
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
