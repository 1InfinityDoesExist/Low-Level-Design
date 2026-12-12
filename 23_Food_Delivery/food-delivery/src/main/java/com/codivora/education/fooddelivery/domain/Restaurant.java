package com.codivora.education.fooddelivery.domain;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class Restaurant {
  private final String id;
  private final String name;
  private final Location location;
  private final Map<String, MenuItem> menu = new LinkedHashMap<>();
  private volatile boolean open = true;

  public Restaurant(String id, String name, Location location) {
    this.id = id;
    this.name = name;
    this.location = location;
  }

  public String id() {
    return id;
  }

  public String name() {
    return name;
  }

  public Location location() {
    return location;
  }

  public boolean isOpen() {
    return open;
  }

  public void setOpen(boolean value) {
    this.open = value;
  }

  public Restaurant addItem(MenuItem item) {
    menu.put(item.id(), item);
    return this;
  }

  public Optional<MenuItem> item(String itemId) {
    return Optional.ofNullable(menu.get(itemId));
  }
}
