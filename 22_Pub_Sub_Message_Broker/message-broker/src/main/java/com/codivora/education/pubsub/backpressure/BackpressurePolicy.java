package com.codivora.education.pubsub.backpressure;

import com.codivora.education.pubsub.domain.Message;
import java.util.concurrent.BlockingQueue;

public interface BackpressurePolicy {
  boolean onFull(BlockingQueue<Message> queue, Message message);

  BackpressureMode mode();
}
