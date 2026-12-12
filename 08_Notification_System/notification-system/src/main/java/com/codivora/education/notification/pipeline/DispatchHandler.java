package com.codivora.education.notification.pipeline;

import com.codivora.education.notification.domain.DeliveryStatus;
import com.codivora.education.notification.domain.SendResult;
import com.codivora.education.notification.queue.NotificationDispatcher;
import com.codivora.education.notification.queue.SendTask;

public final class DispatchHandler extends Handler {
  private final NotificationDispatcher dispatcher;

  public DispatchHandler(NotificationDispatcher dispatcher) {
    this.dispatcher = dispatcher;
  }

  @Override
  protected boolean process(PipelineContext context) {
    SendTask task =
        new SendTask(
            context.notification(),
            context.channel(),
            context.message().orElseThrow(),
            context.notification().priority());
    if (!dispatcher.submit(task)) {
      context.stop(
          new SendResult(
              context.channel(), DeliveryStatus.REJECTED, 0, "queue full (backpressure)"));
      return false;
    }
    context.markDispatched();
    return true;
  }
}
