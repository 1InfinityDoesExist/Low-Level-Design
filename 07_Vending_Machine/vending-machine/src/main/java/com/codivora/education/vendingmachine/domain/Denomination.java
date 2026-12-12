package com.codivora.education.vendingmachine.domain;

import java.util.Comparator;
import java.util.List;

public enum Denomination {
  COIN_1(1),
  COIN_2(2),
  COIN_5(5),
  COIN_10(10),
  NOTE_20(20),
  NOTE_50(50),
  NOTE_100(100);

  private final Money value;

  Denomination(long rupees) {
    this.value = Money.ofRupees(rupees);
  }

  public Money value() {
    return value;
  }

  public static List<Denomination> descendingByValue() {
    return java.util.Arrays.stream(values())
        .sorted(Comparator.comparing(Denomination::value).reversed())
        .toList();
  }
}
