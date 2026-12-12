package com.codivora.education.cache.policy;

import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

public final class FifoEvictionPolicy<K> implements EvictionPolicy<K> {
  private final Set<K> insertionOrder = new LinkedHashSet<>();

  @Override
  public synchronized void recordAccess(K key) {}

  @Override
  public synchronized void recordInsert(K key) {
    insertionOrder.add(key);
  }

  @Override
  public synchronized void recordRemoval(K key) {
    insertionOrder.remove(key);
  }

  @Override
  public synchronized Optional<K> evictionCandidate() {
    return insertionOrder.isEmpty()
        ? Optional.empty()
        : Optional.of(insertionOrder.iterator().next());
  }
}
