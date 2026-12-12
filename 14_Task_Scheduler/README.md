# Task Scheduler — Spring Boot Examples

Aggregator for the Task Scheduler LLD chapter.

## Modules
- `task-scheduler` — an in-process scheduler built from a min-heap + lock/Condition timed
  wait, worker pool, recurring re-arm (fixed-rate vs fixed-delay), cancellation, retries,
  and the `DelayQueue`/`ScheduledThreadPoolExecutor` equivalence.

## Build
```
mvn -q -o compile
```
Then see `task-scheduler/README.md` to run the demo.
