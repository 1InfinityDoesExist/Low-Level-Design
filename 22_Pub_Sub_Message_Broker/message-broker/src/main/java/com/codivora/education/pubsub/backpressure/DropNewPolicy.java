package com.codivora.education.pubsub.backpressure;

import com.codivora.education.pubsub.domain.Message;
import java.util.concurrent.BlockingQueue;

public final class DropNewPolicy implements BackpressurePolicy {
  @Override
  public boolean onFull(BlockingQueue<Message> queue, Message message) {
    return false;
  }

  @Override
  public BackpressureMode mode() {
    return BackpressureMode.DROP_NEW;
  }
}
