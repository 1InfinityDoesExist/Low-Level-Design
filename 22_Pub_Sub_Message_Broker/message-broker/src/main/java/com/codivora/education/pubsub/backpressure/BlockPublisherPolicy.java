package com.codivora.education.pubsub.backpressure;

import com.codivora.education.pubsub.domain.Message;
import java.util.concurrent.BlockingQueue;

public final class BlockPublisherPolicy implements BackpressurePolicy {
  @Override
  public boolean onFull(BlockingQueue<Message> queue, Message message) {
    try {
      queue.put(message);
      return true;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      return false;
    }
  }

  @Override
  public BackpressureMode mode() {
    return BackpressureMode.BLOCK_PUBLISHER;
  }
}
