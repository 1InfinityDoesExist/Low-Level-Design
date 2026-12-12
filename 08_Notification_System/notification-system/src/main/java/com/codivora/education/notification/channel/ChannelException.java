package com.codivora.education.notification.channel;

public abstract class ChannelException extends RuntimeException {
  protected ChannelException(String message) {
    super(message);
  }
}
