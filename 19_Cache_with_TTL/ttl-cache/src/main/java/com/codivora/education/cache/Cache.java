package com.codivora.education.cache;

import java.time.Duration;
import java.util.Optional;

public interface Cache<K, V> {
  Optional<V> get(K key);

  void put(K key, V value, Duration ttl);

  void remove(K key);

  int size();
}
