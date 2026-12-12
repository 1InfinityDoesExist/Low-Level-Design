package com.codivora.education.meeting.factory;

import com.codivora.education.meeting.domain.TimeInterval;
import java.util.List;
import java.util.stream.IntStream;

public final class RecurringMeetingFactory {
  private RecurringMeetingFactory() {}

  public static List<TimeInterval> expandWeekly(TimeInterval first, int occurrences) {
    if (occurrences <= 0) {
      throw new IllegalArgumentException("occurrences must be positive");
    }
    return IntStream.range(0, occurrences)
        .mapToObj(
            week -> new TimeInterval(first.start().plusWeeks(week), first.end().plusWeeks(week)))
        .toList();
  }
}
