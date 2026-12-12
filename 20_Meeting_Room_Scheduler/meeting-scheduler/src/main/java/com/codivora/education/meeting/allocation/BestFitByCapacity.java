package com.codivora.education.meeting.allocation;

import com.codivora.education.meeting.domain.Room;
import java.util.Comparator;
import java.util.List;

public final class BestFitByCapacity implements AllocationStrategy {
  @Override
  public List<Room> rank(List<Room> candidates) {
    return candidates.stream().sorted(Comparator.comparingInt(Room::capacity)).toList();
  }
}
