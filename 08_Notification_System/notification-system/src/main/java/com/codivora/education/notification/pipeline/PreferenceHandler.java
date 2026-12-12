package com.codivora.education.notification.pipeline;

import com.codivora.education.notification.domain.SendResult;
import com.codivora.education.notification.preference.PreferenceStore;

public final class PreferenceHandler extends Handler {
  private final PreferenceStore preferences;

  public PreferenceHandler(PreferenceStore preferences) {
    this.preferences = preferences;
  }

  @Override
  protected boolean process(PipelineContext context) {
    String userId = context.notification().recipient().id();
    if (!preferences.get(userId).isEnabled(context.channel())) {
      context.stop(SendResult.skipped(context.channel(), "user opted out"));
      return false;
    }
    return true;
  }
}
