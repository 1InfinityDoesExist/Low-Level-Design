package com.codivora.education.meeting.algorithm;

import com.codivora.education.meeting.domain.TimeInterval;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public final class MeetingRooms {
  private MeetingRooms() {}

  public static int minRoomsByHeap(List<TimeInterval> meetings) {
    if (meetings.isEmpty()) {
      return 0;
    }
    List<TimeInterval> sorted = new ArrayList<>(meetings);
    sorted.sort(Comparator.comparing(TimeInterval::start));
    PriorityQueue<LocalDateTime> endTimes = new PriorityQueue<>();
    int peak = 0;
    for (TimeInterval meeting : sorted) {
      while (!endTimes.isEmpty() && !endTimes.peek().isAfter(meeting.start())) {
        endTimes.poll();
      }
      endTimes.add(meeting.end());
      peak = Math.max(peak, endTimes.size());
    }
    return peak;
  }

  public static int minRoomsBySweepLine(List<TimeInterval> meetings) {
    List<long[]> events = new ArrayList<>();
    for (TimeInterval meeting : meetings) {
      events.add(new long[] {meeting.start().toEpochSecond(java.time.ZoneOffset.UTC), 1});
      events.add(new long[] {meeting.end().toEpochSecond(java.time.ZoneOffset.UTC), -1});
    }
    events.sort(
        Comparator.<long[]>comparingLong(event -> event[0]).thenComparingLong(event -> event[1]));
    int running = 0;
    int peak = 0;
    for (long[] event : events) {
      running += (int) event[1];
      peak = Math.max(peak, running);
    }
    return peak;
  }
}
