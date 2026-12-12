package com.codivora.education.notification.queue;

import com.codivora.education.notification.domain.SendResult;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class DeadLetterQueue {
  public record DeadLetter(SendTask task, SendResult result) {}

  private final List<DeadLetter> entries = new CopyOnWriteArrayList<>();

  public void add(SendTask task, SendResult result) {
    entries.add(new DeadLetter(task, result));
  }

  public List<DeadLetter> entries() {
    return List.copyOf(entries);
  }

  public int size() {
    return entries.size();
  }
}
