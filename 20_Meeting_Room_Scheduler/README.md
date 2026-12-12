# Meeting Room Scheduler — Spring Boot Examples

Aggregator for the Meeting Room Scheduler LLD deep-dive.

- **meeting-scheduler** — half-open interval overlap, per-room `TreeMap` O(log n) conflict
  checks, minimum-rooms via min-heap and sweep-line (LeetCode 253), best-fit allocation
  Strategy, per-room atomic booking guard, notification Observer, and recurrence Factory.

```
mvn -q -o compile
java -cp meeting-scheduler/target/classes com.codivora.education.meeting.MeetingSchedulerDemo
```
