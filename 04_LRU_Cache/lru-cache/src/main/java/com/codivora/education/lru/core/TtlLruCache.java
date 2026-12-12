package com.codivora.education.lru.core;

import java.util.Objects;
import java.util.Optional;
import java.util.function.LongSupplier;

public final class TtlLruCache<K, V> {
  private final LruCache<K, Expiring<V>> delegate;
  private final long ttlMillis;
  private final LongSupplier clock;

  public TtlLruCache(int capacity, long ttlMillis, LongSupplier clock) {
    if (ttlMillis < 1) {
      throw new IllegalArgumentException("ttl must be >= 1 millis");
    }
    this.delegate = new LruCache<>(capacity);
    this.ttlMillis = ttlMillis;
    this.clock = Objects.requireNonNull(clock, "clock");
  }

  public Optional<V> get(K key) {
    Optional<Expiring<V>> hit = delegate.get(key);
    if (hit.isEmpty()) {
      return Optional.empty();
    }
    Expiring<V> entry = hit.get();
    if (clock.getAsLong() > entry.expiryAt()) {
      delegate.remove(key);
      return Optional.empty();
    }
    return Optional.of(entry.value());
  }

  public void put(K key, V value) {
    delegate.put(key, new Expiring<>(value, clock.getAsLong() + ttlMillis));
  }

  public int size() {
    return delegate.size();
  }
}
