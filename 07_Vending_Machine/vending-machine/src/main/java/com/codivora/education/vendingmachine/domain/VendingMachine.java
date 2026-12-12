package com.codivora.education.vendingmachine.domain;

import com.codivora.education.vendingmachine.exception.InsufficientChangeException;
import com.codivora.education.vendingmachine.exception.OutOfStockException;
import com.codivora.education.vendingmachine.state.DispensingState;
import com.codivora.education.vendingmachine.state.HasMoneyState;
import com.codivora.education.vendingmachine.state.IdleState;
import com.codivora.education.vendingmachine.state.OutOfServiceState;
import com.codivora.education.vendingmachine.state.SoldOutState;
import com.codivora.education.vendingmachine.state.VendingState;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class VendingMachine {
  private final Inventory inventory;
  private final CoinBank bank;
  private final VendingState idle;
  private final VendingState hasMoney;
  private final VendingState dispensing;
  private final VendingState soldOut;
  private final VendingState outOfService;

  private final Map<Denomination, Integer> insertedCoins = new EnumMap<>(Denomination.class);
  private Money balance = Money.ZERO;
  private String selectedSlot;
  private PurchaseResult lastPurchase;
  private Money lastRefund = Money.ZERO;
  private VendingState currentState;

  public VendingMachine(Inventory inventory, CoinBank bank) {
    this.inventory = inventory;
    this.bank = bank;
    this.idle = new IdleState(this);
    this.hasMoney = new HasMoneyState(this);
    this.dispensing = new DispensingState(this);
    this.soldOut = new SoldOutState(this);
    this.outOfService = new OutOfServiceState(this);
    this.currentState = inventory.isEmpty() ? soldOut : idle;
  }

  public void insertMoney(Denomination denom) {
    currentState.insertMoney(denom);
  }

  public Optional<PurchaseResult> selectItem(String slotCode) {
    lastPurchase = null;
    currentState.selectItem(slotCode);
    return Optional.ofNullable(lastPurchase);
  }

  public Money cancel() {
    lastRefund = Money.ZERO;
    currentState.cancel();
    return lastRefund;
  }

  public void addBalance(Denomination denom) {
    balance = balance.plus(denom.value());
    bank.deposit(denom);
    insertedCoins.merge(denom, 1, Integer::sum);
  }

  public Money refundInserted() {
    List<Denomination> coins = new ArrayList<>();
    insertedCoins.forEach(
        (denom, count) -> {
          for (int i = 0; i < count; i++) {
            coins.add(denom);
          }
        });
    bank.withdraw(coins);
    lastRefund = balance;
    insertedCoins.clear();
    balance = Money.ZERO;
    return lastRefund;
  }

  public void selectSlot(String slotCode) {
    this.selectedSlot = slotCode;
  }

  public void performDispense() {
    Slot slot =
        inventory
            .slot(selectedSlot)
            .orElseThrow(() -> new OutOfStockException("unknown slot " + selectedSlot));
    Product product = slot.product();
    Money change = balance.minus(product.price());
    if (!slot.tryDecrement()) {
      refundInserted();
      transitionAfterSale();
      throw new OutOfStockException("slot " + selectedSlot + " sold out");
    }
    List<Denomination> changeCoins =
        bank.dispenseChange(change)
            .orElseThrow(() -> new InsufficientChangeException("cannot make change for " + change));
    insertedCoins.clear();
    balance = Money.ZERO;
    lastPurchase = new PurchaseResult(product, change, changeCoins);
    transitionAfterSale();
  }

  private void transitionAfterSale() {
    setState(inventory.isEmpty() ? soldOut : idle);
  }

  public void restock(String slotCode, int units) {
    Slot slot =
        inventory
            .slot(slotCode)
            .orElseThrow(() -> new IllegalArgumentException("unknown slot " + slotCode));
    slot.refill(units);
    if (currentState == soldOut && !inventory.isEmpty()) {
      setState(idle);
    }
  }

  public void loadCoins(Denomination denom, int count) {
    bank.load(denom, count);
  }

  public void goOutOfService() {
    refundInserted();
    setState(outOfService);
  }

  public void restore() {
    setState(inventory.isEmpty() ? soldOut : idle);
  }

  public boolean inStock(String slotCode) {
    return inventory.inStock(slotCode);
  }

  public Money priceOf(String slotCode) {
    return inventory
        .slot(slotCode)
        .map(slot -> slot.product().price())
        .orElseThrow(() -> new IllegalArgumentException("unknown slot " + slotCode));
  }

  public boolean canMakeChange(Money amount) {
    return bank.canMakeChange(amount);
  }

  public void setLastRefund(Money amount) {
    this.lastRefund = amount;
  }

  public void setState(VendingState state) {
    this.currentState = state;
  }

  public VendingState state() {
    return currentState;
  }

  public VendingState idleState() {
    return idle;
  }

  public VendingState hasMoneyState() {
    return hasMoney;
  }

  public VendingState dispensingState() {
    return dispensing;
  }

  public VendingState soldOutState() {
    return soldOut;
  }

  public VendingState outOfServiceState() {
    return outOfService;
  }

  public Money balance() {
    return balance;
  }

  public Inventory inventory() {
    return inventory;
  }

  public CoinBank bank() {
    return bank;
  }
}
