package com.codivora.education.meeting.domain;

import java.util.Objects;
import java.util.Set;

public final class Room {
  private final String id;
  private final int capacity;
  private final Set<Feature> features;
  private final RoomCalendar calendar = new RoomCalendar();

  public Room(String id, int capacity, Set<Feature> features) {
    this.id = Objects.requireNonNull(id, "id");
    if (capacity <= 0) {
      throw new IllegalArgumentException("capacity must be positive");
    }
    this.capacity = capacity;
    this.features = Set.copyOf(features);
  }

  public String id() {
    return id;
  }

  public int capacity() {
    return capacity;
  }

  public Set<Feature> features() {
    return features;
  }

  public RoomCalendar calendar() {
    return calendar;
  }

  public boolean fits(int requiredCapacity, Set<Feature> requiredFeatures) {
    return capacity >= requiredCapacity && features.containsAll(requiredFeatures);
  }
}
