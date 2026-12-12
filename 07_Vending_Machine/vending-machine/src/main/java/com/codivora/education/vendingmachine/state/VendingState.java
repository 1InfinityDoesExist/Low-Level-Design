package com.codivora.education.vendingmachine.state;

import com.codivora.education.vendingmachine.domain.Denomination;

public interface VendingState {
  void insertMoney(Denomination denom);

  void selectItem(String slotCode);

  void dispense();

  void cancel();

  String name();
}
