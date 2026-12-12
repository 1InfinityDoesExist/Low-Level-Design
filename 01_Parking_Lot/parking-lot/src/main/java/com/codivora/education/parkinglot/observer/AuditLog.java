package com.codivora.education.parkinglot.observer;

import com.codivora.education.parkinglot.domain.SpotType;
import java.util.ArrayList;
import java.util.List;

public final class AuditLog implements SpotObserver {
  private final List<String> entries = new ArrayList<>();

  @Override
  public void onChange(String spotId, SpotType type, SpotEvent event) {
    entries.add(event + " " + spotId + " (" + type + ")");
  }

  public List<String> entries() {
    return List.copyOf(entries);
  }
}
