package com.codivora.education.atm;

import com.codivora.education.atm.auth.PinAuthStrategy;
import com.codivora.education.atm.bank.InMemoryBankService;
import com.codivora.education.atm.cash.BoundedDpDispenseStrategy;
import com.codivora.education.atm.cash.CashDispenser;
import com.codivora.education.atm.cash.CashInventory;
import com.codivora.education.atm.cash.GreedyDispenseStrategy;
import com.codivora.education.atm.domain.Account;
import com.codivora.education.atm.domain.Card;
import com.codivora.education.atm.domain.Denomination;
import com.codivora.education.atm.domain.Money;
import com.codivora.education.atm.domain.OperationType;
import com.codivora.education.atm.exception.AtmException;
import com.codivora.education.atm.exception.CardRetainedException;
import com.codivora.education.atm.exception.InvalidPinException;
import com.codivora.education.atm.hardware.Screen;
import com.codivora.education.atm.machine.Atm;
import com.codivora.education.atm.transaction.TransactionResult;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public final class AtmDemo {
  private AtmDemo() {}

  public static void main(String[] args) throws InterruptedException {
    happyWithdrawal();
    balanceAndDeposit();
    wrongPinRetainsCard();
    insufficientFunds();
    dailyLimitExceeded();
    outOfCashRefuses();
    jamAfterDebitReverses();
    illegalTransition();
    greedyVsDp();
    concurrentDebitAtLedger();
  }

  private static void happyWithdrawal() {
    section("1. State machine happy path: IDLE -> CARD_INSERTED -> AUTHENTICATED -> DISPENSING");
    Rig rig = standardRig(Money.rupees(50000));
    rig.atm().insertCard(rig.card());
    rig.atm().enterPin("1234");
    rig.atm().selectOperation(OperationType.WITHDRAW);
    TransactionResult result = rig.atm().withdraw(Money.rupees(3800));
    print("result -> " + result.message());
    print("machine returned to state " + rig.atm().stateName());
  }

  private static void balanceAndDeposit() {
    section("2. Balance inquiry + deposit (Transaction strategies built by the factory)");
    Rig rig = standardRig(Money.rupees(50000));
    rig.atm().insertCard(rig.card());
    rig.atm().enterPin("1234");
    rig.atm().selectOperation(OperationType.BALANCE_INQUIRY);
    print("balance = " + rig.atm().checkBalance());
    rig.atm().insertCard(rig.card());
    rig.atm().enterPin("1234");
    rig.atm().selectOperation(OperationType.DEPOSIT);
    print("after deposit -> " + rig.atm().deposit(Money.rupees(2500)).message());
  }

  private static void wrongPinRetainsCard() {
    section("3. Wrong PIN x3 -> retain the card (counter lives in CARD_INSERTED)");
    Rig rig = standardRig(Money.rupees(50000));
    rig.atm().insertCard(rig.card());
    for (String pin : new String[] {"0000", "1111", "2222"}) {
      try {
        rig.atm().enterPin(pin);
      } catch (InvalidPinException retry) {
        print("attempt with " + pin + " -> " + retry.getMessage());
      } catch (CardRetainedException retained) {
        print("attempt with " + pin + " -> " + retained.getMessage());
      }
    }
    print("machine state now " + rig.atm().stateName());
  }

  private static void insufficientFunds() {
    section("4. Insufficient FUNDS rejection (a bank fact, distinct from cash)");
    Rig rig = standardRig(Money.rupees(1000));
    rig.atm().insertCard(rig.card());
    rig.atm().enterPin("1234");
    rig.atm().selectOperation(OperationType.WITHDRAW);
    try {
      rig.atm().withdraw(Money.rupees(3800));
    } catch (AtmException rejection) {
      print(rejection.getClass().getSimpleName() + " -> " + rejection.getMessage());
    }
  }

  private static void dailyLimitExceeded() {
    section("5. Daily limit (25000) enforced across two sessions of one account");
    Rig rig = standardRig(Money.rupees(200000));
    withdrawSession(rig, Money.rupees(15000));
    print("first 15000 withdrawn; daily total now 15000");
    try {
      withdrawSession(rig, Money.rupees(15000));
    } catch (AtmException rejection) {
      print(
          "second 15000 -> "
              + rejection.getClass().getSimpleName()
              + ": "
              + rejection.getMessage());
    }
  }

  private static void outOfCashRefuses() {
    section("6. Out of cash / cannot make exact notes -> refuse (never partial)");
    CashInventory inventory = new CashInventory();
    inventory.load(Denomination.RS_2000, 2);
    CashDispenser dispenser = new CashDispenser(inventory, new BoundedDpDispenseStrategy());
    InMemoryBankService bank = new InMemoryBankService();
    Account account = new Account("acc-1", "1234", Money.rupees(50000));
    bank.register(account);
    Atm atm = buildAtm(bank, dispenser);
    Card card = new Card("card-1", "acc-1");
    atm.insertCard(card);
    atm.enterPin("1234");
    atm.selectOperation(OperationType.WITHDRAW);
    try {
      atm.withdraw(Money.rupees(2500));
    } catch (AtmException rejection) {
      print(rejection.getClass().getSimpleName() + " -> " + rejection.getMessage());
    }
  }

  private static void jamAfterDebitReverses() {
    section("7. Integrity: JAM after debit -> compensating reversal restores the balance");
    Rig rig = standardRig(Money.rupees(50000));
    Money before = rig.account().balance();
    rig.atm().insertCard(rig.card());
    rig.atm().enterPin("1234");
    rig.atm().selectOperation(OperationType.WITHDRAW);
    rig.dispenser().armJam();
    try {
      rig.atm().withdraw(Money.rupees(3800));
    } catch (AtmException jam) {
      print("caught " + jam.getClass().getSimpleName() + " -> " + jam.getMessage());
    }
    Money after = rig.account().balance();
    print("balance before " + before + ", after " + after + " (reversal kept ledger correct)");
  }

  private static void illegalTransition() {
    section("8. Illegal transition: withdraw before PIN is impossible by construction");
    Rig rig = standardRig(Money.rupees(50000));
    rig.atm().insertCard(rig.card());
    try {
      rig.atm().withdraw(Money.rupees(1000));
    } catch (AtmException blocked) {
      print(blocked.getClass().getSimpleName() + " -> " + blocked.getMessage());
    }
  }

  private static void greedyVsDp() {
    section("9. Denomination algorithm: greedy fails, bounded-DP succeeds");
    Map<Denomination, Integer> stock = new EnumMap<>(Denomination.class);
    stock.put(Denomination.RS_500, 1);
    stock.put(Denomination.RS_200, 3);
    GreedyDispenseStrategy greedy = new GreedyDispenseStrategy();
    BoundedDpDispenseStrategy dp = new BoundedDpDispenseStrategy();
    print("need 600 from {500x1, 200x3}:");
    print(
        "  " + greedy.label() + " -> " + greedy.plan(600, stock) + " (grabs the 500, then stuck)");
    print("  " + dp.label() + "    -> " + dp.plan(600, stock) + " (3x200)");
  }

  private static void concurrentDebitAtLedger() throws InterruptedException {
    section("10. Concurrency lives at the LEDGER: conditional debit prevents overdraw");
    InMemoryBankService bank = new InMemoryBankService();
    Account shared = new Account("joint-1", "0000", Money.rupees(8000));
    bank.register(shared);
    AtomicInteger winners = new AtomicInteger();
    CountDownLatch start = new CountDownLatch(1);
    Runnable racer =
        () -> {
          await(start);
          if (bank.debit(shared, Money.rupees(5000), "tx-" + Thread.currentThread().getId())) {
            winners.incrementAndGet();
          }
        };
    Thread a = new Thread(racer);
    Thread b = new Thread(racer);
    a.start();
    b.start();
    start.countDown();
    a.join();
    b.join();
    print(
        "two ATMs each debit 5000 of 8000 -> winners = "
            + winners.get()
            + " (exactly one), balance = "
            + shared.balance());
  }

  private static void withdrawSession(Rig rig, Money amount) {
    rig.atm().insertCard(rig.card());
    rig.atm().enterPin("1234");
    rig.atm().selectOperation(OperationType.WITHDRAW);
    rig.atm().withdraw(amount);
  }

  private static CashDispenser wellStockedDispenser() {
    CashInventory inventory = new CashInventory();
    inventory.load(Denomination.RS_2000, 20);
    inventory.load(Denomination.RS_500, 20);
    inventory.load(Denomination.RS_100, 50);
    return new CashDispenser(inventory, new BoundedDpDispenseStrategy());
  }

  private static Atm buildAtm(InMemoryBankService bank, CashDispenser dispenser) {
    return new Atm(bank, dispenser, new Screen(), new PinAuthStrategy(), Money.rupees(25000));
  }

  private static Rig standardRig(Money balance) {
    InMemoryBankService bank = new InMemoryBankService();
    Account account = new Account("acc-1", "1234", balance);
    bank.register(account);
    CashDispenser dispenser = wellStockedDispenser();
    Atm atm = buildAtm(bank, dispenser);
    return new Rig(atm, bank, dispenser, account, new Card("card-1", "acc-1"));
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
      Atm atm, InMemoryBankService bank, CashDispenser dispenser, Account account, Card card) {}
}
