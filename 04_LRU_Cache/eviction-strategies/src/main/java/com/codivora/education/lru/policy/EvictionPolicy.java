package com.codivora.education.lru.policy;

public interface EvictionPolicy<K> {
  void recordAccess(K key);

  void recordInsert(K key);

  K evictCandidate();

  String name();
}
