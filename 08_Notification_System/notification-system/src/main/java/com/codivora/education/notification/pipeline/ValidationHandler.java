package com.codivora.education.notification.pipeline;

import com.codivora.education.notification.domain.DeliveryStatus;
import com.codivora.education.notification.domain.SendResult;
import com.codivora.education.notification.factory.ChannelRegistry;

public final class ValidationHandler extends Handler {
  private final ChannelRegistry registry;

  public ValidationHandler(ChannelRegistry registry) {
    this.registry = registry;
  }

  @Override
  protected boolean process(PipelineContext context) {
    if (!registry.supports(context.channel())) {
      context.stop(
          new SendResult(context.channel(), DeliveryStatus.REJECTED, 0, "unsupported channel"));
      return false;
    }
    return true;
  }
}
