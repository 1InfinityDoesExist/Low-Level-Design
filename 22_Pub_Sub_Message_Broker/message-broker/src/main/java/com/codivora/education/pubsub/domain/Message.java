package com.codivora.education.pubsub.domain;

import java.time.Instant;

public record Message(String id, String payload, Instant timestamp, long offset) {
  public Message {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("message id required");
    }
    if (payload == null) {
      throw new IllegalArgumentException("payload required");
    }
  }
}
