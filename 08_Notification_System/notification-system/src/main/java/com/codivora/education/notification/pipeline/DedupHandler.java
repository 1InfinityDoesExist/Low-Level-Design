package com.codivora.education.notification.pipeline;

import com.codivora.education.notification.dedup.DedupStore;
import com.codivora.education.notification.domain.SendResult;

public final class DedupHandler extends Handler {
  private final DedupStore dedupStore;

  public DedupHandler(DedupStore dedupStore) {
    this.dedupStore = dedupStore;
  }

  @Override
  protected boolean process(PipelineContext context) {
    String eventKey = context.notification().eventType();
    String userId = context.notification().recipient().id();
    if (!dedupStore.markIfFirst(eventKey, userId, context.channel())) {
      context.stop(SendResult.skipped(context.channel(), "duplicate suppressed"));
      return false;
    }
    return true;
  }
}
