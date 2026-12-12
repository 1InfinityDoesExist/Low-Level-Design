package com.codivora.education.pubsub.backpressure;

import com.codivora.education.pubsub.domain.Message;
import java.util.concurrent.BlockingQueue;
import java.util.function.Consumer;

public final class DeadLetterPolicy implements BackpressurePolicy {
  private final Consumer<Message> deadLetterSink;

  public DeadLetterPolicy(Consumer<Message> deadLetterSink) {
    this.deadLetterSink = deadLetterSink;
  }

  @Override
  public boolean onFull(BlockingQueue<Message> queue, Message message) {
    deadLetterSink.accept(message);
    return false;
  }

  @Override
  public BackpressureMode mode() {
    return BackpressureMode.TO_DLQ;
  }
}
