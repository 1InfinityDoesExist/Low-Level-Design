package com.codivora.education.logging.appender;

import com.codivora.education.logging.event.LogEvent;
import com.codivora.education.logging.format.Formatter;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public final class FileAppender implements Appender {
  private final Formatter formatter;
  private final Path path;
  private final BufferedWriter writer;
  private boolean closed;

  public FileAppender(Formatter formatter, Path path) {
    this.formatter = Objects.requireNonNull(formatter, "formatter");
    this.path = Objects.requireNonNull(path, "path");
    try {
      this.writer = Files.newBufferedWriter(path);
    } catch (IOException e) {
      throw new UncheckedIOException("cannot open log file " + path, e);
    }
  }

  public Path path() {
    return path;
  }

  @Override
  public synchronized void append(LogEvent event) {
    if (closed) {
      return;
    }
    try {
      writer.write(formatter.format(event));
      writer.newLine();
      writer.flush();
    } catch (IOException e) {
      throw new UncheckedIOException("cannot write to log file " + path, e);
    }
  }

  @Override
  public synchronized void close() {
    if (closed) {
      return;
    }
    closed = true;
    try {
      writer.close();
    } catch (IOException e) {
      throw new UncheckedIOException("cannot close log file " + path, e);
    }
  }
}
