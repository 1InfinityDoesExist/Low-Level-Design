package com.codivora.education.notification.pipeline;

import com.codivora.education.notification.domain.SendResult;
import com.codivora.education.notification.template.Template;
import com.codivora.education.notification.template.TemplateStore;
import java.util.Optional;

public final class TemplateHandler extends Handler {
  private final TemplateStore templates;

  public TemplateHandler(TemplateStore templates) {
    this.templates = templates;
  }

  @Override
  protected boolean process(PipelineContext context) {
    Optional<Template> template =
        templates.find(
            context.notification().eventType(), context.channel(), context.notification().locale());
    if (template.isEmpty()) {
      context.stop(SendResult.skipped(context.channel(), "no template"));
      return false;
    }
    context.setMessage(
        template
            .get()
            .render(context.notification().recipient(), context.notification().payload()));
    return true;
  }
}
