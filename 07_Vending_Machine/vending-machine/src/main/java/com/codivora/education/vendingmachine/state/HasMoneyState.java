package com.codivora.education.vendingmachine.state;

import com.codivora.education.vendingmachine.domain.Denomination;
import com.codivora.education.vendingmachine.domain.Money;
import com.codivora.education.vendingmachine.domain.VendingMachine;
import com.codivora.education.vendingmachine.exception.InsufficientChangeException;
import com.codivora.education.vendingmachine.exception.InsufficientFundsException;
import com.codivora.education.vendingmachine.exception.OutOfStockException;

public final class HasMoneyState implements VendingState {
  private final VendingMachine machine;

  public HasMoneyState(VendingMachine machine) {
    this.machine = machine;
  }

  @Override
  public void insertMoney(Denomination denom) {
    machine.addBalance(denom);
  }

  @Override
  public void selectItem(String slotCode) {
    if (!machine.inStock(slotCode)) {
      throw new OutOfStockException("slot " + slotCode + " is out of stock");
    }
    Money price = machine.priceOf(slotCode);
    if (machine.balance().isLessThan(price)) {
      throw new InsufficientFundsException(
          "need " + price + " but balance is " + machine.balance());
    }
    Money change = machine.balance().minus(price);
    if (!machine.canMakeChange(change)) {
      Money refunded = machine.refundInserted();
      machine.setState(machine.idleState());
      throw new InsufficientChangeException(
          "cannot make change of " + change + "; refunded " + refunded);
    }
    machine.selectSlot(slotCode);
    machine.setState(machine.dispensingState());
    machine.dispensingState().dispense();
  }

  @Override
  public void dispense() {
    throw new IllegalStateException("select an item first");
  }

  @Override
  public void cancel() {
    machine.refundInserted();
    machine.setState(machine.idleState());
  }

  @Override
  public String name() {
    return "HAS_MONEY";
  }
}
