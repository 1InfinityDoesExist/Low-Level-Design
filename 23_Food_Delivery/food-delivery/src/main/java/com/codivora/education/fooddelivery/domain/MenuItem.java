package com.codivora.education.fooddelivery.domain;

import java.util.concurrent.atomic.AtomicBoolean;

public final class MenuItem {
  private final String id;
  private final String name;
  private final Money price;
  private final AtomicBoolean available;

  public MenuItem(String id, String name, Money price) {
    this.id = id;
    this.name = name;
    this.price = price;
    this.available = new AtomicBoolean(true);
  }

  public String id() {
    return id;
  }

  public String name() {
    return name;
  }

  public Money price() {
    return price;
  }

  public boolean isAvailable() {
    return available.get();
  }

  public void setAvailable(boolean value) {
    available.set(value);
  }
}
