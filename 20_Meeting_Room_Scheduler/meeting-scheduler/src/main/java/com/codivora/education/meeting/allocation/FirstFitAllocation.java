package com.codivora.education.meeting.allocation;

import com.codivora.education.meeting.domain.Room;
import java.util.List;

public final class FirstFitAllocation implements AllocationStrategy {
  @Override
  public List<Room> rank(List<Room> candidates) {
    return List.copyOf(candidates);
  }
}
