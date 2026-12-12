package com.codivora.education.meeting.domain;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public final class RoomCalendar {
  private final TreeMap<LocalDateTime, Meeting> byStart = new TreeMap<>();

  public boolean isFree(TimeInterval interval) {
    Map.Entry<LocalDateTime, Meeting> before = byStart.floorEntry(interval.start());
    if (before != null && before.getValue().interval().end().isAfter(interval.start())) {
      return false;
    }
    Map.Entry<LocalDateTime, Meeting> after = byStart.ceilingEntry(interval.start());
    return after == null || !after.getKey().isBefore(interval.end());
  }

  public void add(Meeting meeting) {
    byStart.put(meeting.interval().start(), meeting);
  }

  public void remove(LocalDateTime start) {
    byStart.remove(start);
  }

  public List<Meeting> meetings() {
    return List.copyOf(byStart.values());
  }

  public Optional<TimeInterval> earliestSlot(
      Duration duration, LocalDateTime from, LocalDateTime to) {
    LocalDateTime cursor = from;
    for (Meeting meeting : byStart.values()) {
      TimeInterval booked = meeting.interval();
      if (!booked.end().isAfter(cursor)) {
        continue;
      }
      if (booked.start().isAfter(cursor)
          && Duration.between(cursor, booked.start()).compareTo(duration) >= 0) {
        return candidate(cursor, duration, to);
      }
      cursor = booked.end();
    }
    return candidate(cursor, duration, to);
  }

  private Optional<TimeInterval> candidate(
      LocalDateTime start, Duration duration, LocalDateTime to) {
    LocalDateTime end = start.plus(duration);
    if (end.isAfter(to)) {
      return Optional.empty();
    }
    return Optional.of(new TimeInterval(start, end));
  }
}
