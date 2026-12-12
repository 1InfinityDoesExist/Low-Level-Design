package com.codivora.education.scheduler.core;

@FunctionalInterface
public interface Clock {
  long nanos();

  Clock MONOTONIC = System::nanoTime;
}
