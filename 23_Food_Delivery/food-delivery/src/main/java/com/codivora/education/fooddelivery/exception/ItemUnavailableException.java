package com.codivora.education.fooddelivery.exception;

import java.util.List;

public class ItemUnavailableException extends RuntimeException {
  private final List<String> items;

  public ItemUnavailableException(List<String> items) {
    super("items unavailable: " + items);
    this.items = List.copyOf(items);
  }

  public List<String> items() {
    return items;
  }
}
