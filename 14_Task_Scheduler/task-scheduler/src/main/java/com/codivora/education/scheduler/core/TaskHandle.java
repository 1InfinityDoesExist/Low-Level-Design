package com.codivora.education.scheduler.core;

import com.codivora.education.scheduler.task.ScheduledTask;
import com.codivora.education.scheduler.task.TaskStatus;

public final class TaskHandle {
  private final ScheduledTask task;
  private final Scheduler scheduler;

  TaskHandle(ScheduledTask task, Scheduler scheduler) {
    this.task = task;
    this.scheduler = scheduler;
  }

  public boolean cancel() {
    return scheduler.cancel(task);
  }

  public TaskStatus status() {
    return task.status();
  }

  public String name() {
    return task.name();
  }

  public long id() {
    return task.id();
  }
}
