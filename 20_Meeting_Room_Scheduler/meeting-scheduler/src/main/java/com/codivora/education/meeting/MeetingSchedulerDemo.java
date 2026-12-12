package com.codivora.education.meeting;

import com.codivora.education.meeting.algorithm.MeetingRooms;
import com.codivora.education.meeting.allocation.BestFitByCapacity;
import com.codivora.education.meeting.domain.Feature;
import com.codivora.education.meeting.domain.Meeting;
import com.codivora.education.meeting.domain.Room;
import com.codivora.education.meeting.domain.TimeInterval;
import com.codivora.education.meeting.domain.User;
import com.codivora.education.meeting.exception.NoRoomAvailableException;
import com.codivora.education.meeting.exception.RoomConflictException;
import com.codivora.education.meeting.factory.RecurringMeetingFactory;
import com.codivora.education.meeting.notification.LoggingNotificationService;
import com.codivora.education.meeting.service.MeetingScheduler;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public final class MeetingSchedulerDemo {
  private static final LocalDateTime DAY = LocalDateTime.of(2026, 3, 2, 0, 0);
  private static final User ALICE = new User("alice", "Alice", "alice@corp.com");
  private static final User BOB = new User("bob", "Bob", "bob@corp.com");

  private MeetingSchedulerDemo() {}

  public static void main(String[] args) throws InterruptedException {
    overlapAndBackToBackDrill();
    conflictRejectionDrill();
    bestFitFindRoomDrill();
    noRoomAvailableDrill();
    minRoomsDrill();
    concurrencyDrill();
    earliestSlotDrill();
    recurringExpansionDrill();
  }

  private static void overlapAndBackToBackDrill() {
    section("1. Half-open interval overlap (back-to-back does not clash)");
    TimeInterval a = iv(10, 11);
    TimeInterval b = iv(11, 12);
    TimeInterval c = iv(10, 12);
    print(a + " vs " + b + " overlap? " + a.overlaps(b) + " (end == next start)");
    print(a + " vs " + c + " overlap? " + a.overlaps(c) + " (shares 10-11)");
  }

  private static void conflictRejectionDrill() {
    section("2. Per-room TreeMap conflict check rejects overlapping bookings");
    MeetingScheduler scheduler = newScheduler();
    scheduler.bookRoom("R1", ALICE, List.of(BOB), iv(10, 11));
    print("booked R1 10-11");
    TimeInterval overlapping =
        new TimeInterval(DAY.withHour(10).withMinute(30), DAY.withHour(11).withMinute(30));
    try {
      scheduler.bookRoom("R1", BOB, List.of(), overlapping);
    } catch (RoomConflictException e) {
      print("overlapping 10:30-11:30 -> rejected: " + e.getMessage());
    }
    Meeting backToBack = scheduler.bookRoom("R1", BOB, List.of(), iv(11, 12));
    print("back-to-back 11-12 -> booked " + backToBack.id().substring(0, 8) + " (no clash)");
  }

  private static void bestFitFindRoomDrill() {
    section("3. find-available-room with best-fit by capacity");
    MeetingScheduler scheduler = newScheduler();
    Meeting first =
        scheduler.findAndBook(ALICE, List.of(BOB), iv(14, 15), 6, Set.of(Feature.PROJECTOR));
    print("request cap 6 + projector -> booked room " + first.roomId() + " (smallest fitting)");
    Meeting second =
        scheduler.findAndBook(BOB, List.of(), iv(14, 15), 6, Set.of(Feature.PROJECTOR));
    print("same slot again -> booked room " + second.roomId() + " (R2 busy, next best)");
  }

  private static void noRoomAvailableDrill() {
    section("4. No room fits the request");
    MeetingScheduler scheduler = newScheduler();
    try {
      scheduler.findAndBook(ALICE, List.of(), iv(9, 10), 50, Set.of());
    } catch (NoRoomAvailableException e) {
      print("request cap 50 -> " + e.getMessage());
    }
  }

  private static void minRoomsDrill() {
    section("5. Minimum rooms needed (heap and sweep-line agree)");
    List<TimeInterval> meetings = List.of(iv(1, 5), iv(2, 4), iv(3, 8), iv(6, 9));
    print(
        "meetings [1,5)[2,4)[3,8)[6,9) -> heap "
            + MeetingRooms.minRoomsByHeap(meetings)
            + ", sweep-line "
            + MeetingRooms.minRoomsBySweepLine(meetings));
    List<TimeInterval> chain = List.of(iv(10, 11), iv(11, 12), iv(12, 13));
    print("back-to-back [10,11)[11,12)[12,13) -> " + MeetingRooms.minRoomsByHeap(chain) + " room");
  }

  private static void concurrencyDrill() throws InterruptedException {
    section("6. Double-booking race: per-room atomic claim picks one");
    MeetingScheduler scheduler = newScheduler();
    TimeInterval slot = iv(16, 17);
    AtomicInteger winners = new AtomicInteger();
    AtomicInteger losers = new AtomicInteger();
    CountDownLatch start = new CountDownLatch(1);
    Runnable a = attempt(scheduler, ALICE, slot, start, winners, losers);
    Runnable b = attempt(scheduler, BOB, slot, start, winners, losers);
    Thread ta = new Thread(a);
    Thread tb = new Thread(b);
    ta.start();
    tb.start();
    start.countDown();
    ta.join();
    tb.join();
    print(
        "two organizers, R1 16-17 -> winners "
            + winners.get()
            + ", conflict losers "
            + losers.get());
  }

  private static void earliestSlotDrill() {
    section("7. Earliest free slot search");
    MeetingScheduler scheduler = newScheduler();
    scheduler.bookRoom("R1", ALICE, List.of(), iv(10, 11));
    scheduler.bookRoom("R1", ALICE, List.of(), iv(11, 12));
    var slot = scheduler.earliestSlot("R1", Duration.ofHours(1), DAY.withHour(9), DAY.withHour(18));
    print(
        "R1 busy 10-12; earliest 60-min slot from 09:00 -> "
            + slot.map(TimeInterval::toString).orElse("<none>"));
  }

  private static void recurringExpansionDrill() {
    section("8. Recurring meeting expanded within a horizon (Factory)");
    TimeInterval first = iv(10, 11);
    List<TimeInterval> weekly = RecurringMeetingFactory.expandWeekly(first, 4);
    MeetingScheduler scheduler = newScheduler();
    weekly.forEach(instance -> scheduler.bookRoom("R1", ALICE, List.of(BOB), instance));
    print(
        "expanded 4 weekly instances -> "
            + weekly.size()
            + " bookings, min rooms across them = "
            + MeetingRooms.minRoomsByHeap(weekly));
  }

  private static Runnable attempt(
      MeetingScheduler scheduler,
      User organizer,
      TimeInterval slot,
      CountDownLatch start,
      AtomicInteger winners,
      AtomicInteger losers) {
    return () -> {
      await(start);
      try {
        scheduler.bookRoom("R1", organizer, List.of(), slot);
        winners.incrementAndGet();
      } catch (RoomConflictException e) {
        losers.incrementAndGet();
      }
    };
  }

  private static MeetingScheduler newScheduler() {
    MeetingScheduler scheduler =
        new MeetingScheduler(new BestFitByCapacity(), new LoggingNotificationService());
    scheduler.registerRoom(new Room("R1", 4, Set.of()));
    scheduler.registerRoom(new Room("R2", 6, Set.of(Feature.PROJECTOR)));
    scheduler.registerRoom(new Room("R3", 8, Set.of(Feature.PROJECTOR, Feature.VIDEO_CONFERENCE)));
    scheduler.registerRoom(
        new Room(
            "R4", 20, Set.of(Feature.PROJECTOR, Feature.VIDEO_CONFERENCE, Feature.WHITEBOARD)));
    return scheduler;
  }

  private static TimeInterval iv(int startHour, int endHour) {
    return new TimeInterval(DAY.withHour(startHour), DAY.withHour(endHour));
  }

  private static void await(CountDownLatch latch) {
    try {
      latch.await();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
