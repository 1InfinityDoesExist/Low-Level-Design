package com.codivora.education.lru.policy;

import java.util.LinkedHashSet;
import java.util.NoSuchElementException;

public final class FifoPolicy<K> implements EvictionPolicy<K> {
  private final LinkedHashSet<K> insertionOrder = new LinkedHashSet<>();

  @Override
  public void recordAccess(K key) {}

  @Override
  public void recordInsert(K key) {
    insertionOrder.add(key);
  }

  @Override
  public K evictCandidate() {
    K victim =
        insertionOrder.stream()
            .findFirst()
            .orElseThrow(() -> new NoSuchElementException("nothing to evict"));
    insertionOrder.remove(victim);
    return victim;
  }

  @Override
  public String name() {
    return "FIFO";
  }
}
