package com.codivora.education.logging.appender;

import com.codivora.education.logging.event.LogEvent;

public interface Appender {
  void append(LogEvent event);

  void close();
}
