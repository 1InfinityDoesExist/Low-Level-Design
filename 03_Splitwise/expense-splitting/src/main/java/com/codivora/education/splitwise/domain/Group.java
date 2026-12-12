package com.codivora.education.splitwise.domain;

import java.util.List;
import java.util.Objects;

public record Group(String id, String name, List<User> members) {
  public Group {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(name, "name");
    Objects.requireNonNull(members, "members");
    if (members.isEmpty()) {
      throw new IllegalArgumentException("a group needs at least one member");
    }
    members = List.copyOf(members);
  }

  public boolean hasMember(String userId) {
    return members.stream().anyMatch(member -> member.id().equals(userId));
  }
}
