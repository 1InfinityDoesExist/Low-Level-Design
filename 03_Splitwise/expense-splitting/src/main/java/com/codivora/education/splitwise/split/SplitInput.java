package com.codivora.education.splitwise.split;

import java.util.List;
import java.util.Objects;

public record SplitInput(SplitType type, List<String> participants, List<Long> parts) {
  public SplitInput {
    Objects.requireNonNull(type, "type");
    Objects.requireNonNull(participants, "participants");
    Objects.requireNonNull(parts, "parts");
    if (participants.isEmpty()) {
      throw new IllegalArgumentException("expense needs at least one participant");
    }
    participants = List.copyOf(participants);
    parts = List.copyOf(parts);
  }

  public static SplitInput equal(List<String> participants) {
    return new SplitInput(SplitType.EQUAL, participants, List.of());
  }

  public static SplitInput of(SplitType type, List<String> participants, List<Long> parts) {
    return new SplitInput(type, participants, parts);
  }

  public int size() {
    return participants.size();
  }
}
