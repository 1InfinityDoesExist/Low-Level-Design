package com.codivora.education.lru.core;

record Expiring<V>(V value, long expiryAt) {}
