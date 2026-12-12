package com.codivora.education.booking.domain;

public record Movie(String id, String title, int runtimeMinutes, String language) {
  public Movie {
    if (title == null || title.isBlank()) {
      throw new IllegalArgumentException("movie title must not be blank");
    }
    if (runtimeMinutes <= 0) {
      throw new IllegalArgumentException("runtime must be positive");
    }
  }
}
