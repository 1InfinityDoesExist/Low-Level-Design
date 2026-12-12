package com.codivora.education.meeting.allocation;

import com.codivora.education.meeting.domain.Room;
import java.util.List;

public interface AllocationStrategy {
  List<Room> rank(List<Room> candidates);
}
