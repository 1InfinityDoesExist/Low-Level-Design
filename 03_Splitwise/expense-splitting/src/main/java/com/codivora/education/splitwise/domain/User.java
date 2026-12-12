package com.codivora.education.splitwise.domain;

import java.util.Objects;

public record User(String id, String name) {
  public User {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(name, "name");
    if (id.isBlank()) {
      throw new IllegalArgumentException("user id must not be blank");
    }
  }
}
