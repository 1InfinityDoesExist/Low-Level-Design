package com.codivora.education.lru.policy;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

public final class Cache<K, V> {
  private final int capacity;
  private final Map<K, V> store = new HashMap<>();
  private final EvictionPolicy<K> policy;

  public Cache(int capacity, EvictionPolicy<K> policy) {
    if (capacity < 1) {
      throw new IllegalArgumentException("capacity must be >= 1");
    }
    this.capacity = capacity;
    this.policy = Objects.requireNonNull(policy, "policy");
  }

  public Optional<V> get(K key) {
    V value = store.get(key);
    if (value == null) {
      return Optional.empty();
    }
    policy.recordAccess(key);
    return Optional.of(value);
  }

  public Optional<K> put(K key, V value) {
    Objects.requireNonNull(key, "key");
    Objects.requireNonNull(value, "value");
    if (store.containsKey(key)) {
      store.put(key, value);
      policy.recordAccess(key);
      return Optional.empty();
    }
    Optional<K> evicted = Optional.empty();
    if (store.size() == capacity) {
      K victim = policy.evictCandidate();
      store.remove(victim);
      evicted = Optional.of(victim);
    }
    store.put(key, value);
    policy.recordInsert(key);
    return evicted;
  }

  public boolean containsKey(K key) {
    return store.containsKey(key);
  }

  public int size() {
    return store.size();
  }

  public String policyName() {
    return policy.name();
  }

  public Set<K> keys() {
    return new TreeSet<>(store.keySet());
  }
}
