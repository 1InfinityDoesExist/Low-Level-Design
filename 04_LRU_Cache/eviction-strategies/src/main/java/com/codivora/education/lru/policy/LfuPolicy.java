package com.codivora.education.lru.policy;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.NoSuchElementException;

public final class LfuPolicy<K> implements EvictionPolicy<K> {
  private final Map<K, Integer> frequency = new HashMap<>();
  private final Map<Integer, LinkedHashSet<K>> buckets = new HashMap<>();
  private int minFrequency = 0;

  @Override
  public void recordInsert(K key) {
    frequency.put(key, 1);
    buckets.computeIfAbsent(1, freq -> new LinkedHashSet<>()).add(key);
    minFrequency = 1;
  }

  @Override
  public void recordAccess(K key) {
    int current = frequency.get(key);
    LinkedHashSet<K> bucket = buckets.get(current);
    bucket.remove(key);
    if (bucket.isEmpty()) {
      buckets.remove(current);
      if (current == minFrequency) {
        minFrequency++;
      }
    }
    int next = current + 1;
    frequency.put(key, next);
    buckets.computeIfAbsent(next, freq -> new LinkedHashSet<>()).add(key);
  }

  @Override
  public K evictCandidate() {
    LinkedHashSet<K> bucket = buckets.get(minFrequency);
    if (bucket == null || bucket.isEmpty()) {
      throw new NoSuchElementException("nothing to evict");
    }
    K victim = bucket.iterator().next();
    bucket.remove(victim);
    if (bucket.isEmpty()) {
      buckets.remove(minFrequency);
    }
    frequency.remove(victim);
    return victim;
  }

  @Override
  public String name() {
    return "LFU";
  }
}
