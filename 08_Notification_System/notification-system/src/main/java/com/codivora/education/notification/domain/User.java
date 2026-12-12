package com.codivora.education.notification.domain;

public record User(String id, String name, String email, String phone, String deviceToken) {
  public User {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("user id required");
    }
  }
}
