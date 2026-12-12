package com.codivora.education.notification.template;

import com.codivora.education.notification.domain.ChannelType;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class TemplateStore {
  private static final String DEFAULT_LOCALE = "en";
  private final Map<String, Template> templates = new HashMap<>();

  public void register(Template template) {
    templates.put(key(template.eventType(), template.channel(), template.locale()), template);
  }

  public Optional<Template> find(String eventType, ChannelType channel, String locale) {
    Template exact = templates.get(key(eventType, channel, locale));
    if (exact != null) {
      return Optional.of(exact);
    }
    return Optional.ofNullable(templates.get(key(eventType, channel, DEFAULT_LOCALE)));
  }

  private static String key(String eventType, ChannelType channel, String locale) {
    return eventType + ":" + channel + ":" + locale;
  }
}
