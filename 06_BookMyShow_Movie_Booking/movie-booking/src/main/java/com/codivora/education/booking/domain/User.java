package com.codivora.education.booking.domain;

public record User(String id, String name, String email) {
  public User {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("user id must not be blank");
    }
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("user name must not be blank");
    }
  }
}
