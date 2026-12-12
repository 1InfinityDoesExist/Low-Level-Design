package com.codivora.education.vendingmachine.domain;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class Inventory {
  private final Map<String, Slot> slots = new LinkedHashMap<>();

  public void addSlot(Slot slot) {
    slots.put(slot.code(), slot);
  }

  public Optional<Slot> slot(String code) {
    return Optional.ofNullable(slots.get(code));
  }

  public boolean inStock(String code) {
    return slot(code).map(Slot::inStock).orElse(false);
  }

  public boolean isEmpty() {
    return slots.values().stream().noneMatch(Slot::inStock);
  }

  public Map<String, Integer> snapshot() {
    Map<String, Integer> view = new LinkedHashMap<>();
    slots.forEach((code, slot) -> view.put(code, slot.quantity()));
    return view;
  }
}
