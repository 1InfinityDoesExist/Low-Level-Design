package com.codivora.education.cache;

import com.codivora.education.cache.clock.Clock;
import com.codivora.education.cache.observer.RemovalCause;
import com.codivora.education.cache.observer.RemovalListener;
import com.codivora.education.cache.policy.EvictionPolicy;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.locks.ReentrantLock;

public final class TtlCache<K, V> implements Cache<K, V> {
  private final ConcurrentHashMap<K, CacheEntry<V>> map = new ConcurrentHashMap<>();
  private final List<RemovalListener<K, V>> listeners = new CopyOnWriteArrayList<>();
  private final ReentrantLock writeLock = new ReentrantLock();
  private final int capacity;
  private final EvictionPolicy<K> policy;
  private final Clock clock;

  public TtlCache(int capacity, EvictionPolicy<K> policy, Clock clock) {
    if (capacity <= 0) {
      throw new IllegalArgumentException("capacity must be positive");
    }
    this.capacity = capacity;
    this.policy = policy;
    this.clock = clock;
  }

  public void addRemovalListener(RemovalListener<K, V> listener) {
    listeners.add(listener);
  }

  @Override
  public Optional<V> get(K key) {
    CacheEntry<V> entry = map.get(key);
    if (entry == null) {
      return Optional.empty();
    }
    if (entry.isExpired(clock.nanoTime())) {
      removeIfSame(key, entry, RemovalCause.EXPIRED);
      return Optional.empty();
    }
    policy.recordAccess(key);
    return Optional.ofNullable(entry.value());
  }

  @Override
  public void put(K key, V value, Duration ttl) {
    CacheEntry<V> entry = new CacheEntry<>(value, clock.nanoTime() + ttl.toNanos());
    writeLock.lock();
    try {
      CacheEntry<V> previous = map.put(key, entry);
      policy.recordInsert(key);
      if (previous != null) {
        notifyListeners(key, previous.value(), RemovalCause.REPLACED);
      } else if (map.size() > capacity) {
        evictOne(key);
      }
    } finally {
      writeLock.unlock();
    }
  }

  @Override
  public void remove(K key) {
    CacheEntry<V> previous = map.remove(key);
    if (previous != null) {
      policy.recordRemoval(key);
      notifyListeners(key, previous.value(), RemovalCause.EXPLICIT);
    }
  }

  @Override
  public int size() {
    return map.size();
  }

  public int evictExpired() {
    long now = clock.nanoTime();
    return (int)
        map.entrySet().stream()
            .filter(
                entry ->
                    entry.getValue().isExpired(now)
                        && removeIfSame(entry.getKey(), entry.getValue(), RemovalCause.EXPIRED))
            .count();
  }

  public int evictExpiredSampled(int sampleSize, int maxRounds) {
    int evicted = 0;
    for (int round = 0; round < maxRounds; round++) {
      List<K> keys = new ArrayList<>(map.keySet());
      if (keys.isEmpty()) {
        break;
      }
      int sample = Math.min(sampleSize, keys.size());
      int expiredInSample = 0;
      long now = clock.nanoTime();
      for (int i = 0; i < sample; i++) {
        K key = keys.get(ThreadLocalRandom.current().nextInt(keys.size()));
        CacheEntry<V> entry = map.get(key);
        if (entry != null
            && entry.isExpired(now)
            && removeIfSame(key, entry, RemovalCause.EXPIRED)) {
          evicted++;
          expiredInSample++;
        }
      }
      if (expiredInSample * 4 < sample) {
        break;
      }
    }
    return evicted;
  }

  private void evictOne(K insertedKey) {
    long now = clock.nanoTime();
    boolean expiredRemoved =
        map.entrySet().stream()
            .anyMatch(
                entry ->
                    !entry.getKey().equals(insertedKey)
                        && entry.getValue().isExpired(now)
                        && removeIfSame(entry.getKey(), entry.getValue(), RemovalCause.EXPIRED));
    if (expiredRemoved) {
      return;
    }
    Optional<K> victim = policy.evictionCandidate();
    if (victim.isPresent() && !victim.get().equals(insertedKey)) {
      CacheEntry<V> entry = map.get(victim.get());
      if (entry != null) {
        removeIfSame(victim.get(), entry, RemovalCause.CAPACITY);
      }
    }
  }

  private boolean removeIfSame(K key, CacheEntry<V> expected, RemovalCause cause) {
    if (map.remove(key, expected)) {
      policy.recordRemoval(key);
      notifyListeners(key, expected.value(), cause);
      return true;
    }
    return false;
  }

  private void notifyListeners(K key, V value, RemovalCause cause) {
    listeners.forEach(listener -> listener.onRemoval(key, value, cause));
  }
}
