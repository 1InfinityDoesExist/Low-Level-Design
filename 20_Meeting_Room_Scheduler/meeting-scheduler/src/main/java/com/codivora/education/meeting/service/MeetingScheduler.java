package com.codivora.education.meeting.service;

import com.codivora.education.meeting.algorithm.MeetingRooms;
import com.codivora.education.meeting.allocation.AllocationStrategy;
import com.codivora.education.meeting.domain.Feature;
import com.codivora.education.meeting.domain.Meeting;
import com.codivora.education.meeting.domain.Room;
import com.codivora.education.meeting.domain.TimeInterval;
import com.codivora.education.meeting.domain.User;
import com.codivora.education.meeting.exception.MeetingNotFoundException;
import com.codivora.education.meeting.exception.NoRoomAvailableException;
import com.codivora.education.meeting.exception.RoomConflictException;
import com.codivora.education.meeting.exception.RoomNotFoundException;
import com.codivora.education.meeting.notification.NotificationService;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class MeetingScheduler {
  private final ConcurrentHashMap<String, Room> rooms = new ConcurrentHashMap<>();
  private final ConcurrentHashMap<String, Meeting> meetings = new ConcurrentHashMap<>();
  private final AllocationStrategy strategy;
  private final NotificationService notifier;

  public MeetingScheduler(AllocationStrategy strategy, NotificationService notifier) {
    this.strategy = strategy;
    this.notifier = notifier;
  }

  public void registerRoom(Room room) {
    rooms.put(room.id(), room);
  }

  public Room room(String roomId) {
    Room room = rooms.get(roomId);
    if (room == null) {
      throw new RoomNotFoundException("unknown room: " + roomId);
    }
    return room;
  }

  public Meeting bookRoom(
      String roomId, User organizer, List<User> attendees, TimeInterval interval) {
    Room room = room(roomId);
    Meeting meeting;
    synchronized (room) {
      if (!room.calendar().isFree(interval)) {
        throw new RoomConflictException("room " + roomId + " is busy during " + interval);
      }
      meeting = new Meeting(UUID.randomUUID().toString(), interval, organizer, attendees, roomId);
      room.calendar().add(meeting);
      meetings.put(meeting.id(), meeting);
    }
    notifier.notify(participants(meeting), "BOOKED " + roomId + " " + interval);
    return meeting;
  }

  public Meeting findAndBook(
      User organizer,
      List<User> attendees,
      TimeInterval interval,
      int capacity,
      Set<Feature> features) {
    List<Room> candidates =
        rooms.values().stream().filter(room -> room.fits(capacity, features)).toList();
    for (Room room : strategy.rank(candidates)) {
      synchronized (room) {
        if (room.calendar().isFree(interval)) {
          Meeting meeting =
              new Meeting(UUID.randomUUID().toString(), interval, organizer, attendees, room.id());
          room.calendar().add(meeting);
          meetings.put(meeting.id(), meeting);
          notifier.notify(participants(meeting), "BOOKED " + room.id() + " " + interval);
          return meeting;
        }
      }
    }
    throw new NoRoomAvailableException(
        "no room fits capacity " + capacity + " " + features + " during " + interval);
  }

  public void cancel(String meetingId) {
    Meeting meeting = meetings.get(meetingId);
    if (meeting == null) {
      throw new MeetingNotFoundException("unknown meeting: " + meetingId);
    }
    Room room = room(meeting.roomId());
    synchronized (room) {
      room.calendar().remove(meeting.interval().start());
      meetings.remove(meetingId);
    }
    notifier.notify(
        participants(meeting), "CANCELLED " + meeting.roomId() + " " + meeting.interval());
  }

  public List<String> availableRooms(TimeInterval interval, int capacity, Set<Feature> features) {
    return rooms.values().stream()
        .filter(room -> room.fits(capacity, features))
        .filter(room -> isFreeLocked(room, interval))
        .map(Room::id)
        .toList();
  }

  private static boolean isFreeLocked(Room room, TimeInterval interval) {
    synchronized (room) {
      return room.calendar().isFree(interval);
    }
  }

  public List<Meeting> listByUser(String userId) {
    return meetings.values().stream().filter(meeting -> involvesUser(meeting, userId)).toList();
  }

  public Optional<TimeInterval> earliestSlot(
      String roomId, Duration duration, LocalDateTime from, LocalDateTime to) {
    Room room = room(roomId);
    synchronized (room) {
      return room.calendar().earliestSlot(duration, from, to);
    }
  }

  public int minRoomsNeeded(List<TimeInterval> intervals) {
    return MeetingRooms.minRoomsByHeap(intervals);
  }

  private boolean involvesUser(Meeting meeting, String userId) {
    if (meeting.organizer().id().equals(userId)) {
      return true;
    }
    return meeting.attendees().stream().anyMatch(user -> user.id().equals(userId));
  }

  private List<User> participants(Meeting meeting) {
    List<User> people = new ArrayList<>();
    people.add(meeting.organizer());
    people.addAll(meeting.attendees());
    return people;
  }
}
