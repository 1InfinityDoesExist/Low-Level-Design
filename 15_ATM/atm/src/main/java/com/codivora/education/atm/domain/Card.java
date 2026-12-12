package com.codivora.education.atm.domain;

import java.util.Objects;

public record Card(String cardNumber, String accountNumber) {
  public Card {
    Objects.requireNonNull(cardNumber, "cardNumber");
    Objects.requireNonNull(accountNumber, "accountNumber");
    if (cardNumber.isBlank() || accountNumber.isBlank()) {
      throw new IllegalArgumentException("card and account numbers must not be blank");
    }
  }
}
