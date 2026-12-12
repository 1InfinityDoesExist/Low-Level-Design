package com.codivora.education.parkinglot.domain;

public final class CashPayment extends Payment {
  public CashPayment(Money amount) {
    super(amount);
  }

  @Override
  public String pay() {
    return "collected " + amount() + " in cash";
  }
}
