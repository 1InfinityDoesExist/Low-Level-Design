package com.codivora.education.logging.format;

import com.codivora.education.logging.event.LogEvent;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Map;

public final class JsonLayout implements Formatter {
  @Override
  public String format(LogEvent event) {
    String timestamp =
        DateTimeFormatter.ISO_INSTANT.format(event.timestamp().truncatedTo(ChronoUnit.MILLIS));
    StringBuilder sb = new StringBuilder();
    sb.append('{');
    field(sb, "ts", timestamp).append(',');
    field(sb, "level", event.level().toString()).append(',');
    field(sb, "logger", event.loggerName()).append(',');
    field(sb, "thread", event.threadName()).append(',');
    field(sb, "msg", event.message());
    for (Map.Entry<String, String> entry : event.context().entrySet()) {
      sb.append(',');
      field(sb, entry.getKey(), entry.getValue());
    }
    sb.append('}');
    return sb.toString();
  }

  private StringBuilder field(StringBuilder sb, String key, String value) {
    return sb.append('"').append(key).append("\":\"").append(escape(value)).append('"');
  }

  private String escape(String value) {
    return value.replace("\\", "\\\\").replace("\"", "\\\"");
  }
}
