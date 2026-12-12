package com.codivora.education.logging.format;

import com.codivora.education.logging.event.LogEvent;

public interface Formatter {
  String format(LogEvent event);
}
