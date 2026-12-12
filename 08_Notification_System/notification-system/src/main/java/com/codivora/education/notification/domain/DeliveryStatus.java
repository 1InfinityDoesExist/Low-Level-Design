package com.codivora.education.notification.domain;

public enum DeliveryStatus {
  QUEUED,
  SENT,
  SKIPPED,
  THROTTLED,
  REJECTED,
  DEAD_LETTERED
}
