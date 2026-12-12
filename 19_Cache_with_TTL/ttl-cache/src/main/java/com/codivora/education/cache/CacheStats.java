package com.codivora.education.cache;

public record CacheStats(long hits, long misses, long puts) {
  public double hitRate() {
    long total = hits + misses;
    return total == 0 ? 0.0 : (double) hits / total;
  }
}
