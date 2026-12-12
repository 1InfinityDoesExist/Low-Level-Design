package com.codivora.education.ratelimiter;

public interface RateLimiter {
  boolean allow(String clientId);

  String algorithm();
}
