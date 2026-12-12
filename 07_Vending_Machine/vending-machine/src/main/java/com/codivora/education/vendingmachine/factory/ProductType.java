package com.codivora.education.vendingmachine.factory;

public enum ProductType {
  COKE("Coke", 25),
  WATER("Water", 20),
  CHIPS("Chips", 15),
  JUICE("Juice", 35);

  private final String displayName;
  private final long rupees;

  ProductType(String displayName, long rupees) {
    this.displayName = displayName;
    this.rupees = rupees;
  }

  public String displayName() {
    return displayName;
  }

  public long rupees() {
    return rupees;
  }
}
