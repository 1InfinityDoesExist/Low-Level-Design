package com.codivora.education.vendingmachine.factory;

import com.codivora.education.vendingmachine.change.GreedyChangeStrategy;
import com.codivora.education.vendingmachine.domain.CoinBank;
import com.codivora.education.vendingmachine.domain.Denomination;
import com.codivora.education.vendingmachine.domain.Inventory;
import com.codivora.education.vendingmachine.domain.Slot;
import com.codivora.education.vendingmachine.domain.VendingMachine;

public final class VendingMachineFactory {
  private VendingMachineFactory() {}

  public static VendingMachine standardMachine() {
    Inventory inventory = new Inventory();
    inventory.addSlot(new Slot("A1", ProductFactory.create(ProductType.COKE), 3));
    inventory.addSlot(new Slot("A2", ProductFactory.create(ProductType.WATER), 2));
    inventory.addSlot(new Slot("B1", ProductFactory.create(ProductType.CHIPS), 5));
    inventory.addSlot(new Slot("B2", ProductFactory.create(ProductType.JUICE), 1));

    CoinBank bank = new CoinBank(new GreedyChangeStrategy());
    bank.load(Denomination.COIN_1, 10);
    bank.load(Denomination.COIN_2, 10);
    bank.load(Denomination.COIN_5, 10);
    bank.load(Denomination.COIN_10, 10);
    bank.load(Denomination.NOTE_20, 5);
    bank.load(Denomination.NOTE_50, 5);
    bank.load(Denomination.NOTE_100, 2);
    return new VendingMachine(inventory, bank);
  }

  public static VendingMachine noChangeMachine() {
    Inventory inventory = new Inventory();
    inventory.addSlot(new Slot("A1", ProductFactory.create(ProductType.CHIPS), 3));

    CoinBank bank = new CoinBank(new GreedyChangeStrategy());
    bank.load(Denomination.NOTE_20, 5);
    return new VendingMachine(inventory, bank);
  }
}
