package com.codivora.education.pubsub.backpressure;

public enum BackpressureMode {
  BLOCK_PUBLISHER,
  DROP_OLDEST,
  DROP_NEW,
  TO_DLQ
}
