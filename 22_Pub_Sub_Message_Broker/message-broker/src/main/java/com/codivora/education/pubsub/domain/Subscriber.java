package com.codivora.education.pubsub.domain;

public interface Subscriber {
  void onMessage(Message message);
}
