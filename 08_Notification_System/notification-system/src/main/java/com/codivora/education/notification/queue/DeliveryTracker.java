package com.codivora.education.notification.queue;

import com.codivora.education.notification.domain.SendResult;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class DeliveryTracker {
  private final List<SendResult> results = new CopyOnWriteArrayList<>();

  public void record(SendResult result) {
    results.add(result);
  }

  public List<SendResult> results() {
    return List.copyOf(results);
  }
}
