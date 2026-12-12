package com.codivora.education.cache;

public final class CacheEntry<V> {
  private final V value;
  private final long expireAtNanos;

  public CacheEntry(V value, long expireAtNanos) {
    this.value = value;
    this.expireAtNanos = expireAtNanos;
  }

  public V value() {
    return value;
  }

  public long expireAtNanos() {
    return expireAtNanos;
  }

  public boolean isExpired(long nowNanos) {
    return nowNanos - expireAtNanos >= 0;
  }
}
