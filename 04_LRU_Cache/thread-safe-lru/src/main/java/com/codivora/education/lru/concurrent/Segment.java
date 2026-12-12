package com.codivora.education.lru.concurrent;

import com.codivora.education.lru.core.LruCache;
import java.util.concurrent.locks.ReentrantLock;

final class Segment<K, V> {
  final LruCache<K, V> cache;
  final ReentrantLock lock = new ReentrantLock();

  Segment(int capacity) {
    this.cache = new LruCache<>(capacity);
  }
}
