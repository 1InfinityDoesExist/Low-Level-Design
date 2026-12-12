package com.codivora.education.scheduler;

import com.codivora.education.scheduler.core.NaiveSleepScheduler;
import com.codivora.education.scheduler.core.Scheduler;
import com.codivora.education.scheduler.core.TaskHandle;
import com.codivora.education.scheduler.policy.FixedDelayPolicy;
import com.codivora.education.scheduler.policy.FixedRatePolicy;
import com.codivora.education.scheduler.policy.NextRunPolicy;
import com.codivora.education.scheduler.task.ScheduledTask;
import com.codivora.education.scheduler.task.TaskFactory;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.DelayQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class SchedulerDemo {
  private SchedulerDemo() {}

  public static void main(String[] args) throws InterruptedException {
    List<String> deadLetters = Collections.synchronizedList(new ArrayList<>());
    Scheduler scheduler = Scheduler.withWorkers(4, task -> deadLetters.add(task.name()));
    scheduler.start();

    oneOffFlow(scheduler);
    priorityTieBreak();
    waitForEarliest(scheduler);
    naiveOversleep();
    rateVsDelayPolicies();
    recurringReArm(scheduler);
    cancelBeforeRun(scheduler);
    retryWithBackoff(scheduler, deadLetters);
    workerPoolSeparation(scheduler);
    delayQueueEquivalence();

    scheduler.shutdown();
  }

  private static void oneOffFlow(Scheduler scheduler) throws InterruptedException {
    section("1. One-off: peek -> wait-until-due -> pop -> dispatch to a worker");
    CountDownLatch done = new CountDownLatch(1);
    long target = scheduler.now() + ms(120);
    scheduler.scheduleAt(
        "send-email",
        () -> {
          print("body ran on thread " + Thread.currentThread().getName());
          done.countDown();
        },
        target,
        0);
    print("scheduled send-email ~120ms out; dispatcher blocks (no busy-wait) until due");
    done.await();
  }

  private static void priorityTieBreak() {
    section("2. Priority tie-break in the min-heap (same due time -> higher priority first)");
    long base = System.nanoTime();
    PriorityQueue<ScheduledTask> heap = new PriorityQueue<>();
    heap.add(TaskFactory.oneOff("due100-p0", () -> {}, base + ms(100), 0));
    heap.add(TaskFactory.oneOff("due100-p9", () -> {}, base + ms(100), 9));
    heap.add(TaskFactory.oneOff("due50-p0", () -> {}, base + ms(50), 0));
    List<String> order = new ArrayList<>();
    while (!heap.isEmpty()) {
      order.add(heap.poll().name());
    }
    print("heap pop order = " + order + " (earliest first, then priority)");
  }

  private static void waitForEarliest(Scheduler scheduler) throws InterruptedException {
    section("3. Wait-for-earliest: an earlier task arrives mid-wait -> signal -> re-peek");
    scheduler.scheduleAt("far@250", () -> {}, scheduler.now() + ms(250), 0);
    print("far@250 scheduled; dispatcher settles to wait ~250ms");
    Thread.sleep(40L);
    long nearTarget = scheduler.now() + ms(60);
    long[] late = new long[1];
    CountDownLatch done = new CountDownLatch(1);
    scheduler.scheduleAt(
        "near@+60",
        () -> {
          late[0] = (System.nanoTime() - nearTarget) / 1_000_000L;
          done.countDown();
        },
        nearTarget,
        0);
    print("near@+60 submitted after 40ms (earlier than far) -> condition signalled");
    done.await();
    print("near fired " + late[0] + "ms after target -> " + verdict(late[0]));
  }

  private static void naiveOversleep() throws InterruptedException {
    section("4. Contrast: naive Thread.sleep(delay) OVERSLEEPS the earlier arrival");
    NaiveSleepScheduler naive = new NaiveSleepScheduler();
    naive.start();
    naive.submit(TaskFactory.oneOff("far@250", () -> {}, System.nanoTime() + ms(250)));
    Thread.sleep(40L);
    long nearTarget = System.nanoTime() + ms(60);
    long[] late = new long[1];
    CountDownLatch done = new CountDownLatch(1);
    naive.submit(
        TaskFactory.oneOff(
            "near@+60",
            () -> {
              late[0] = (System.nanoTime() - nearTarget) / 1_000_000L;
              done.countDown();
            },
            nearTarget));
    done.await();
    naive.stop();
    print("near fired " + late[0] + "ms after target -> " + verdict(late[0]) + " (oversleep bug)");
  }

  private static void rateVsDelayPolicies() {
    section("5. Recurring semantics: fixed-RATE (grid) vs fixed-DELAY (spaced from finish)");
    NextRunPolicy rate = new FixedRatePolicy();
    NextRunPolicy delay = new FixedDelayPolicy();
    print("period=10s, each run 4s:");
    print("  fixed-rate  fires at " + fireGrid(rate, 10, 4, 3) + " (grid from start)");
    print("  fixed-delay fires at " + fireGrid(delay, 10, 4, 3) + " (spaced from finish)");
    print("period=10s, a run OVERRUNS to 15s:");
    print("  fixed-rate  grid " + fireGrid(rate, 10, 15, 3) + " -> t=10 hits mid-run -> PILE-UP");
    print("  fixed-delay fires " + fireGrid(delay, 10, 15, 3) + " -> never overlaps");
  }

  private static void recurringReArm(Scheduler scheduler) throws InterruptedException {
    section("6. Recurring re-arm (fixed-delay), live for 3 runs then cancel");
    CountDownLatch three = new CountDownLatch(3);
    List<Long> offsets = Collections.synchronizedList(new ArrayList<>());
    long base = scheduler.now();
    TaskHandle handle =
        scheduler.scheduleRecurring(
            "heartbeat",
            () -> {
              offsets.add((scheduler.now() - base) / 1_000_000L);
              three.countDown();
            },
            Duration.ofMillis(40),
            Duration.ofMillis(60),
            new FixedDelayPolicy());
    three.await();
    handle.cancel();
    print("heartbeat ran at ~" + offsets + " ms (first ~40, then +~60 from each finish)");
    print("after cancel -> status " + handle.status());
  }

  private static void cancelBeforeRun(Scheduler scheduler) throws InterruptedException {
    section("7. Cancel before run -> task never executes");
    boolean[] ran = {false};
    TaskHandle handle =
        scheduler.scheduleAfter("nightly-report", () -> ran[0] = true, Duration.ofMillis(220));
    Thread.sleep(30L);
    boolean cancelled = handle.cancel();
    Thread.sleep(250L);
    print("cancel() -> " + cancelled + ", status=" + handle.status() + ", body ran? " + ran[0]);
  }

  private static void retryWithBackoff(Scheduler scheduler, List<String> deadLetters)
      throws InterruptedException {
    section("8. Retry with backoff: fails twice, succeeds on attempt 3");
    CountDownLatch ok = new CountDownLatch(1);
    AtomicInteger tries = new AtomicInteger();
    scheduler.scheduleRetryable(
        "charge-card",
        () -> {
          int n = tries.incrementAndGet();
          if (n < 3) {
            throw new IllegalStateException("gateway timeout attempt " + n);
          }
          ok.countDown();
        },
        Duration.ofMillis(20),
        3,
        Duration.ofMillis(25));
    ok.await();
    print("charge-card succeeded after " + tries.get() + " attempts");

    TaskHandle poison =
        scheduler.scheduleRetryable(
            "broken-job",
            () -> {
              throw new IllegalStateException("boom");
            },
            Duration.ofMillis(20),
            2,
            Duration.ofMillis(20));
    Thread.sleep(150L);
    print(
        "broken-job final status -> "
            + poison.status()
            + ", dead-letters="
            + deadLetters
            + " (never silently dropped)");
  }

  private static void workerPoolSeparation(Scheduler scheduler) throws InterruptedException {
    section("9. Worker-pool separation: a slow body never blocks the clock");
    scheduler.scheduleAfter("slow-body-200ms", () -> sleepQuietly(200L), Duration.ofMillis(20));
    long quickTarget = scheduler.now() + ms(60);
    long[] late = new long[1];
    CountDownLatch done = new CountDownLatch(1);
    scheduler.scheduleAt(
        "quick@+60",
        () -> {
          late[0] = (scheduler.now() - quickTarget) / 1_000_000L;
          done.countDown();
        },
        quickTarget,
        0);
    done.await();
    print(
        "quick fired "
            + late[0]
            + "ms after target -> "
            + verdict(late[0])
            + " (slow body ran on the pool, not the dispatcher)");
  }

  private static void delayQueueEquivalence() throws InterruptedException {
    section("10. JDK equivalence: ScheduledTask is Delayed -> drop straight into a DelayQueue");
    DelayQueue<ScheduledTask> queue = new DelayQueue<>();
    long base = System.nanoTime();
    queue.put(TaskFactory.oneOff("C@120", () -> {}, base + ms(120)));
    queue.put(TaskFactory.oneOff("A@40", () -> {}, base + ms(40)));
    queue.put(TaskFactory.oneOff("B@80", () -> {}, base + ms(80)));
    for (int i = 0; i < 3; i++) {
      ScheduledTask task = queue.take();
      long at = (System.nanoTime() - base) / 1_000_000L;
      print("take() blocked on getDelay, released " + task.name() + " at ~" + at + "ms");
    }
  }

  private static String fireGrid(NextRunPolicy policy, long periodSec, long runSec, int count) {
    Duration period = Duration.ofSeconds(periodSec);
    long runNanos = TimeUnit.SECONDS.toNanos(runSec);
    List<Long> fires = new ArrayList<>();
    long scheduled = 0L;
    for (int i = 0; i < count; i++) {
      fires.add(TimeUnit.NANOSECONDS.toSeconds(scheduled));
      long finished = scheduled + runNanos;
      scheduled = policy.nextRunNanos(scheduled, finished, period);
    }
    return fires + "s";
  }

  private static long ms(long millis) {
    return TimeUnit.MILLISECONDS.toNanos(millis);
  }

  private static String verdict(long lateMs) {
    return lateMs < 40L ? "ON TIME" : "LATE by " + lateMs + "ms";
  }

  private static void sleepQuietly(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException interrupted) {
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
