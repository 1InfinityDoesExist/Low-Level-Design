package com.codivora.education.splitwise.dto;

import com.codivora.education.splitwise.domain.Group;
import com.codivora.education.splitwise.domain.User;
import java.util.List;

public record GroupResponse(String id, String name, List<String> members) {
  public static GroupResponse from(Group group) {
    return new GroupResponse(
        group.id(), group.name(), group.members().stream().map(User::id).toList());
  }
}
