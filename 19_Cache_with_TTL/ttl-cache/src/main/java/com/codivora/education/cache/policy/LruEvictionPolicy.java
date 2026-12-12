package com.codivora.education.cache.policy;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class LruEvictionPolicy<K> implements EvictionPolicy<K> {
  private static final boolean ACCESS_ORDER = true;
  private final Map<K, Boolean> recency = new LinkedHashMap<>(16, 0.75f, ACCESS_ORDER);

  @Override
  public synchronized void recordAccess(K key) {
    recency.get(key);
  }

  @Override
  public synchronized void recordInsert(K key) {
    recency.put(key, Boolean.TRUE);
  }

  @Override
  public synchronized void recordRemoval(K key) {
    recency.remove(key);
  }

  @Override
  public synchronized Optional<K> evictionCandidate() {
    return recency.isEmpty() ? Optional.empty() : Optional.of(recency.keySet().iterator().next());
  }
}
