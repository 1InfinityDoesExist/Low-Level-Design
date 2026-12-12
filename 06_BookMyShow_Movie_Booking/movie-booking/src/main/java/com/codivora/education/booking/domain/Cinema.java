package com.codivora.education.booking.domain;

import java.util.List;

public record Cinema(String id, String name, String city, List<Screen> screens) {
  public Cinema {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("cinema name must not be blank");
    }
    screens = List.copyOf(screens);
  }
}
