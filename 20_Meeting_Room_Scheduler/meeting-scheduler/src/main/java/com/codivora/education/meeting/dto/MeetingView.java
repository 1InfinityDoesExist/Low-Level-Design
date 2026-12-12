package com.codivora.education.meeting.dto;

import com.codivora.education.meeting.domain.Meeting;

public record MeetingView(
    String meetingId, String roomId, String organizer, String start, String end) {
  public static MeetingView from(Meeting meeting) {
    return new MeetingView(
        meeting.id(),
        meeting.roomId(),
        meeting.organizer().name(),
        meeting.interval().start().toString(),
        meeting.interval().end().toString());
  }
}
