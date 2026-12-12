package com.codivora.education.lru.policy;

import java.util.LinkedHashSet;
import java.util.NoSuchElementException;

public final class LruPolicy<K> implements EvictionPolicy<K> {
  private final LinkedHashSet<K> recency = new LinkedHashSet<>();

  @Override
  public void recordAccess(K key) {
    recency.remove(key);
    recency.add(key);
  }

  @Override
  public void recordInsert(K key) {
    recency.add(key);
  }

  @Override
  public K evictCandidate() {
    K victim = firstOrThrow();
    recency.remove(victim);
    return victim;
  }

  @Override
  public String name() {
    return "LRU";
  }

  private K firstOrThrow() {
    return recency.stream()
        .findFirst()
        .orElseThrow(() -> new NoSuchElementException("nothing to evict"));
  }
}
