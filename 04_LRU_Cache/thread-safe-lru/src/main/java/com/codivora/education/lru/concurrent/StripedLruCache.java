package com.codivora.education.lru.concurrent;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;

public final class StripedLruCache<K, V> {
  private final List<Segment<K, V>> segments = new ArrayList<>();
  private final int segmentCount;

  public StripedLruCache(int totalCapacity, int segmentCount) {
    if (segmentCount < 1) {
      throw new IllegalArgumentException("segmentCount must be >= 1");
    }
    if (totalCapacity < segmentCount) {
      throw new IllegalArgumentException("totalCapacity must be >= segmentCount");
    }
    this.segmentCount = segmentCount;
    int perSegment = totalCapacity / segmentCount;
    IntStream.range(0, segmentCount).forEach(i -> segments.add(new Segment<>(perSegment)));
  }

  public Optional<V> get(K key) {
    Segment<K, V> segment = segmentFor(key);
    segment.lock.lock();
    try {
      return segment.cache.get(key);
    } finally {
      segment.lock.unlock();
    }
  }

  public Optional<K> put(K key, V value) {
    Segment<K, V> segment = segmentFor(key);
    segment.lock.lock();
    try {
      return segment.cache.put(key, value);
    } finally {
      segment.lock.unlock();
    }
  }

  public int segmentOf(K key) {
    return Math.floorMod(Objects.requireNonNull(key, "key").hashCode(), segmentCount);
  }

  public int segmentSize(int index) {
    Segment<K, V> segment = segments.get(index);
    segment.lock.lock();
    try {
      return segment.cache.size();
    } finally {
      segment.lock.unlock();
    }
  }

  public int segmentCount() {
    return segmentCount;
  }

  public int size() {
    return IntStream.range(0, segmentCount).map(this::segmentSize).sum();
  }

  private Segment<K, V> segmentFor(K key) {
    return segments.get(segmentOf(key));
  }
}
