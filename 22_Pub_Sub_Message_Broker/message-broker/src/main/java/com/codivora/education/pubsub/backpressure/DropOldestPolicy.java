package com.codivora.education.pubsub.backpressure;

import com.codivora.education.pubsub.domain.Message;
import java.util.concurrent.BlockingQueue;

public final class DropOldestPolicy implements BackpressurePolicy {
  @Override
  public boolean onFull(BlockingQueue<Message> queue, Message message) {
    queue.poll();
    return queue.offer(message);
  }

  @Override
  public BackpressureMode mode() {
    return BackpressureMode.DROP_OLDEST;
  }
}
