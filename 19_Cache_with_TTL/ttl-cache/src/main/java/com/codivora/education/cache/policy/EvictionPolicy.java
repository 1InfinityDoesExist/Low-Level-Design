package com.codivora.education.cache.policy;

import java.util.Optional;

public interface EvictionPolicy<K> {
  void recordAccess(K key);

  void recordInsert(K key);

  void recordRemoval(K key);

  Optional<K> evictionCandidate();
}
