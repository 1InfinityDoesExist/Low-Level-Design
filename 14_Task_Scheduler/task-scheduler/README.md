# Task Scheduler (LLD)

Runnable module for the Task Scheduler deep-dive. It builds an in-process scheduler from
scratch — a min-heap ordered by next-run-time plus a single dispatcher thread that blocks
exactly until the earliest task is due — and demonstrates every mechanism and edge case
the chapter teaches.

## What it demonstrates
- **Core mechanism**: `Scheduler` = a `PriorityQueue<ScheduledTask>` (min-heap by
  next-run-time) guarded by one `ReentrantLock` + `Condition`; the dispatcher does
  `awaitNanos(delayToHead)` (timed wait, never a busy-poll) and hands task BODIES to a
  worker `ExecutorService` so a slow task never blocks scheduling.
- **Wait-for-earliest puzzle**: submitting an earlier task signals the condition so the
  dispatcher re-peeks (drill 3). `NaiveSleepScheduler` shows the `Thread.sleep(delay)`
  oversleep bug for contrast (drill 4).
- **Recurring re-arm as Strategy**: `NextRunPolicy` with `FixedRatePolicy` (grid from
  start, can pile up) vs `FixedDelayPolicy` (spaced from finish, never overlaps) — drills
  5 and 6.
- **Cancellation** via `TaskHandle` (drill 7), **retries with backoff** and a dead-letter
  hook (drill 8), **worker-pool separation** (drill 9).
- **JDK equivalence**: `ScheduledTask implements Delayed`, so it drops straight into a
  `java.util.concurrent.DelayQueue` whose `take()` is exactly the timed wait we hand-rolled
  (drill 10) — the guts of `ScheduledThreadPoolExecutor`.
- **Patterns**: Command (`ScheduledTask` wraps a `Runnable`), Strategy (`NextRunPolicy`),
  Factory (`TaskFactory`), Producer-Consumer (submit vs dispatch over the heap), Singleton
  (one `Scheduler`). Monotonic `nanoTime` clock for delays (`Clock.MONOTONIC`).

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes com.codivora.education.scheduler.SchedulerDemo
```
