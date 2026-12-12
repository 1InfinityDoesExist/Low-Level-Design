package com.codivora.education.meeting.controller;

import com.codivora.education.meeting.domain.Feature;
import com.codivora.education.meeting.domain.Meeting;
import com.codivora.education.meeting.domain.TimeInterval;
import com.codivora.education.meeting.domain.User;
import com.codivora.education.meeting.dto.AvailabilityView;
import com.codivora.education.meeting.dto.BookRoomRequest;
import com.codivora.education.meeting.dto.FindAndBookRequest;
import com.codivora.education.meeting.dto.MeetingView;
import com.codivora.education.meeting.dto.MinRoomsRequest;
import com.codivora.education.meeting.dto.MinRoomsView;
import com.codivora.education.meeting.service.MeetingScheduler;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MeetingController {
  private final MeetingScheduler scheduler;

  public MeetingController(MeetingScheduler scheduler) {
    this.scheduler = scheduler;
  }

  @PostMapping("/rooms/{roomId}/meetings")
  public ResponseEntity<MeetingView> bookRoom(
      @PathVariable String roomId, @Valid @RequestBody BookRoomRequest request) {
    TimeInterval interval = new TimeInterval(request.start(), request.end());
    Meeting meeting = scheduler.bookRoom(roomId, user(request.organizer()), List.of(), interval);
    return ResponseEntity.status(HttpStatus.CREATED).body(MeetingView.from(meeting));
  }

  @PostMapping("/meetings/find-and-book")
  public ResponseEntity<MeetingView> findAndBook(@Valid @RequestBody FindAndBookRequest request) {
    TimeInterval interval = new TimeInterval(request.start(), request.end());
    Meeting meeting =
        scheduler.findAndBook(
            user(request.organizer()), List.of(), interval, request.capacity(), request.features());
    return ResponseEntity.status(HttpStatus.CREATED).body(MeetingView.from(meeting));
  }

  @DeleteMapping("/meetings/{meetingId}")
  public ResponseEntity<Void> cancel(@PathVariable String meetingId) {
    scheduler.cancel(meetingId);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/rooms/availability")
  public AvailabilityView availability(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
      @RequestParam(defaultValue = "1") int capacity,
      @RequestParam(required = false) Set<Feature> features) {
    Set<Feature> required = features == null ? Set.of() : features;
    TimeInterval interval = new TimeInterval(start, end);
    List<String> free = scheduler.availableRooms(interval, capacity, required);
    return new AvailabilityView(start.toString(), end.toString(), capacity, required, free);
  }

  @GetMapping("/users/{userId}/meetings")
  public List<MeetingView> listByUser(@PathVariable String userId) {
    return scheduler.listByUser(userId).stream().map(MeetingView::from).toList();
  }

  @PostMapping("/meetings/min-rooms")
  public MinRoomsView minRooms(@Valid @RequestBody MinRoomsRequest request) {
    List<TimeInterval> intervals =
        request.intervals().stream().map(interval -> interval.toInterval()).toList();
    return new MinRoomsView(intervals.size(), scheduler.minRoomsNeeded(intervals));
  }

  private User user(String name) {
    return new User(name, name, name + "@corp.com");
  }
}
