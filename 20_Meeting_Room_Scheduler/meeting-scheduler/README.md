# Meeting Room Scheduler (LLD)

Runnable Spring Boot module for the Meeting Room Scheduler deep-dive: book rooms for time
intervals without conflicts. The crux is **interval-overlap detection** (a per-room
`TreeMap` floor/ceiling check in O(log n)), the classic **minimum-rooms** sweep-line/heap
algorithm, and the same **atomic per-room** double-booking guard as seats/hotels.

## What it demonstrates
- **Half-open `TimeInterval` [start, end)**: overlap iff `aStart < bEnd && bStart < aEnd`, so
  back-to-back meetings (10-11, 11-12) never clash.
- **O(log n) conflict check**: `RoomCalendar` keeps meetings in a `TreeMap<start, Meeting>`;
  `isFree` checks only the `floorEntry` (previous) and `ceilingEntry` (next) neighbours.
- **Minimum rooms needed (LeetCode 253)**: `MeetingRooms.minRoomsByHeap` (min-heap of end
  times, reuse a room when its meeting ended by the next start) and `minRoomsBySweepLine`
  (peak concurrency, end-before-start tie-break) — both agree.
- **Booking flow**: filter rooms by capacity + features, conflict-check survivors, pick by a
  pluggable `AllocationStrategy` (`FirstFitAllocation`, `BestFitByCapacity`), then reserve.
- **Concurrency**: `findAndBook` / `bookRoom` do the check-and-insert inside a
  `synchronized (room)` block — fine-grained, so different rooms never contend; the
  last-slot race resolves to exactly one winner.
- **Observer** `NotificationService` alerts attendees on book/cancel. **Factory**
  `RecurringMeetingFactory` expands a weekly recurrence within a horizon. Also
  `earliestSlot` search and `minRoomsNeeded`.

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes com.codivora.education.meeting.MeetingSchedulerDemo
```

## Run the REST service
```
mvn -q spring-boot:run
./curl.sh
```
Endpoints: `POST /rooms/{roomId}/meetings`, `POST /meetings/find-and-book`,
`DELETE /meetings/{id}`, `GET /rooms/availability`, `GET /users/{userId}/meetings`,
`POST /meetings/min-rooms`. Seeded rooms: `R1` (cap 4), `R2` (6, projector),
`R3` (8, projector + video), `R4` (20, all features).
