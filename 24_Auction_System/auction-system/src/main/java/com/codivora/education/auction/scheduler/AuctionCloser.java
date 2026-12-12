package com.codivora.education.auction.scheduler;

import com.codivora.education.auction.domain.Auction;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public final class AuctionCloser {
  private final ScheduledExecutorService scheduler;
  private final Map<String, ScheduledFuture<?>> tasks = new ConcurrentHashMap<>();

  public AuctionCloser() {
    this.scheduler =
        Executors.newSingleThreadScheduledExecutor(
            runnable -> {
              Thread thread = new Thread(runnable, "auction-closer");
              thread.setDaemon(true);
              return thread;
            });
  }

  public void schedule(Auction auction) {
    long delayMillis = Math.max(0, Duration.between(Instant.now(), auction.endTime()).toMillis());
    ScheduledFuture<?> future =
        scheduler.schedule(auction::close, delayMillis, TimeUnit.MILLISECONDS);
    ScheduledFuture<?> previous = tasks.put(auction.id(), future);
    if (previous != null) {
      previous.cancel(false);
    }
  }

  public void reschedule(Auction auction) {
    schedule(auction);
  }

  public void cancel(String auctionId) {
    ScheduledFuture<?> future = tasks.remove(auctionId);
    if (future != null) {
      future.cancel(false);
    }
  }

  public void shutdown() {
    scheduler.shutdownNow();
  }
}
