package com.codivora.education.cache;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public final class StatsCache<K, V> implements Cache<K, V> {
  private final Cache<K, V> delegate;
  private final AtomicLong hits = new AtomicLong();
  private final AtomicLong misses = new AtomicLong();
  private final AtomicLong puts = new AtomicLong();

  public StatsCache(Cache<K, V> delegate) {
    this.delegate = delegate;
  }

  @Override
  public Optional<V> get(K key) {
    Optional<V> value = delegate.get(key);
    if (value.isPresent()) {
      hits.incrementAndGet();
    } else {
      misses.incrementAndGet();
    }
    return value;
  }

  @Override
  public void put(K key, V value, Duration ttl) {
    puts.incrementAndGet();
    delegate.put(key, value, ttl);
  }

  @Override
  public void remove(K key) {
    delegate.remove(key);
  }

  @Override
  public int size() {
    return delegate.size();
  }

  public CacheStats stats() {
    return new CacheStats(hits.get(), misses.get(), puts.get());
  }
}
