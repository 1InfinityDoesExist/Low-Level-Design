package com.codivora.education.lru.concurrent;

import com.codivora.education.lru.core.LruCache;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

public final class SynchronizedLruCache<K, V> {
  private final LruCache<K, V> delegate;
  private final ReentrantLock lock = new ReentrantLock();

  public SynchronizedLruCache(int capacity) {
    this.delegate = new LruCache<>(capacity);
  }

  public Optional<V> get(K key) {
    lock.lock();
    try {
      return delegate.get(key);
    } finally {
      lock.unlock();
    }
  }

  public Optional<K> put(K key, V value) {
    lock.lock();
    try {
      return delegate.put(key, value);
    } finally {
      lock.unlock();
    }
  }

  public int size() {
    lock.lock();
    try {
      return delegate.size();
    } finally {
      lock.unlock();
    }
  }

  public List<K> recencyOrder() {
    lock.lock();
    try {
      return delegate.recencyOrder();
    } finally {
      lock.unlock();
    }
  }
}
