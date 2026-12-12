package com.codivora.education.notification.pipeline;

import com.codivora.education.notification.domain.ChannelType;
import com.codivora.education.notification.domain.Message;
import com.codivora.education.notification.domain.Notification;
import com.codivora.education.notification.domain.SendResult;
import java.util.Optional;

public final class PipelineContext {
  private final Notification notification;
  private final ChannelType channel;
  private Message message;
  private SendResult shortCircuit;
  private boolean dispatched;

  public PipelineContext(Notification notification, ChannelType channel) {
    this.notification = notification;
    this.channel = channel;
  }

  public Notification notification() {
    return notification;
  }

  public ChannelType channel() {
    return channel;
  }

  public Optional<Message> message() {
    return Optional.ofNullable(message);
  }

  public void setMessage(Message message) {
    this.message = message;
  }

  public void stop(SendResult result) {
    this.shortCircuit = result;
  }

  public Optional<SendResult> shortCircuit() {
    return Optional.ofNullable(shortCircuit);
  }

  public void markDispatched() {
    this.dispatched = true;
  }

  public boolean dispatched() {
    return dispatched;
  }
}
