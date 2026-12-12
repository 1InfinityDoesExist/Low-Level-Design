package com.codivora.education.notification.pipeline;

public abstract class Handler {
  private Handler next;

  public Handler setNext(Handler next) {
    this.next = next;
    return next;
  }

  public final void handle(PipelineContext context) {
    if (!process(context)) {
      return;
    }
    if (next != null) {
      next.handle(context);
    }
  }

  protected abstract boolean process(PipelineContext context);
}
