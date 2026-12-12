package com.codivora.education.notification.dedup;

import com.codivora.education.notification.domain.ChannelType;
import java.util.concurrent.ConcurrentHashMap;

public final class DedupStore {
  private final ConcurrentHashMap<String, Boolean> seen = new ConcurrentHashMap<>();

  public boolean markIfFirst(String eventKey, String userId, ChannelType channel) {
    String key = eventKey + "|" + userId + "|" + channel;
    return seen.putIfAbsent(key, Boolean.TRUE) == null;
  }

  public int size() {
    return seen.size();
  }
}
