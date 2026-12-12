package com.codivora.education.snakeladder.board;

import java.util.LinkedHashMap;
import java.util.Map;

public final class BoardFactory {
  private static final int STANDARD_SIZE = 100;

  private BoardFactory() {}

  public static Board standard() {
    return new Board(STANDARD_SIZE, standardJumps(), new ExactFinishRule(), false);
  }

  public static Board withRule(MoveRule rule) {
    return new Board(STANDARD_SIZE, standardJumps(), rule, false);
  }

  public static Board chained() {
    Map<Integer, Integer> jumps = new LinkedHashMap<>();
    jumps.put(4, 62);
    jumps.put(62, 19);
    return new Board(STANDARD_SIZE, jumps, new ExactFinishRule(), true);
  }

  public static Board cyclic() {
    Map<Integer, Integer> jumps = new LinkedHashMap<>();
    jumps.put(4, 25);
    jumps.put(25, 4);
    return new Board(STANDARD_SIZE, jumps, new ExactFinishRule(), true);
  }

  private static Map<Integer, Integer> standardJumps() {
    Map<Integer, Integer> jumps = new LinkedHashMap<>();
    jumps.put(1, 38);
    jumps.put(4, 14);
    jumps.put(9, 31);
    jumps.put(21, 42);
    jumps.put(28, 84);
    jumps.put(36, 44);
    jumps.put(51, 67);
    jumps.put(71, 91);
    jumps.put(80, 100);
    jumps.put(16, 6);
    jumps.put(47, 26);
    jumps.put(49, 11);
    jumps.put(56, 53);
    jumps.put(62, 19);
    jumps.put(64, 60);
    jumps.put(87, 24);
    jumps.put(93, 73);
    jumps.put(95, 75);
    jumps.put(98, 78);
    return jumps;
  }
}
