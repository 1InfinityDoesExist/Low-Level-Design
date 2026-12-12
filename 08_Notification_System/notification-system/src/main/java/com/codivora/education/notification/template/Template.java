package com.codivora.education.notification.template;

import com.codivora.education.notification.domain.ChannelType;
import com.codivora.education.notification.domain.Message;
import com.codivora.education.notification.domain.User;
import java.util.Map;

public record Template(
    String eventType, ChannelType channel, String locale, String subject, String body) {
  public Message render(User user, Map<String, Object> payload) {
    return new Message(fill(subject, user, payload), fill(body, user, payload));
  }

  private static String fill(String template, User user, Map<String, Object> payload) {
    String rendered = template.replace("${name}", user.name() == null ? "" : user.name());
    for (Map.Entry<String, Object> entry : payload.entrySet()) {
      rendered = rendered.replace("${" + entry.getKey() + "}", String.valueOf(entry.getValue()));
    }
    return rendered;
  }
}
