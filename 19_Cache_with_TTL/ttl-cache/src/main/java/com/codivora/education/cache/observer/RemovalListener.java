package com.codivora.education.cache.observer;

public interface RemovalListener<K, V> {
  void onRemoval(K key, V value, RemovalCause cause);
}
