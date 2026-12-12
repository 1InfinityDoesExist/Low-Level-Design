package com.codivora.education.lru.core;

import java.util.LinkedHashMap;
import java.util.Map;

public final class LinkedHashMapLruCache<K, V> extends LinkedHashMap<K, V> {
  private final int capacity;

  public LinkedHashMapLruCache(int capacity) {
    super(capacity < 1 ? 1 : capacity, 0.75f, true);
    this.capacity = requirePositive(capacity);
  }

  @Override
  protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
    return size() > capacity;
  }

  private static int requirePositive(int capacity) {
    if (capacity < 1) {
      throw new IllegalArgumentException("capacity must be >= 1");
    }
    return capacity;
  }
}
