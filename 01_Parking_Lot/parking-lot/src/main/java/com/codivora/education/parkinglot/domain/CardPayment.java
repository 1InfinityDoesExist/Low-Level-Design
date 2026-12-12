package com.codivora.education.parkinglot.domain;

public final class CardPayment extends Payment {
  private final String maskedCard;

  public CardPayment(Money amount, String maskedCard) {
    super(amount);
    this.maskedCard = maskedCard;
  }

  @Override
  public String pay() {
    return "charged " + amount() + " to card " + maskedCard;
  }
}
