package com.codivora.education.meeting.domain;

import java.util.List;

public record Meeting(
    String id, TimeInterval interval, User organizer, List<User> attendees, String roomId) {
  public Meeting {
    attendees = List.copyOf(attendees);
  }
}
