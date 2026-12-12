package com.codivora.education.logging.event;

import java.util.HashMap;
import java.util.Map;

public final class Mdc {
  private static final ThreadLocal<Map<String, String>> CONTEXT =
      ThreadLocal.withInitial(HashMap::new);

  private Mdc() {}

  public static void put(String key, String value) {
    CONTEXT.get().put(key, value);
  }

  public static void remove(String key) {
    CONTEXT.get().remove(key);
  }

  public static void clear() {
    CONTEXT.get().clear();
  }

  public static Map<String, String> snapshot() {
    return Map.copyOf(CONTEXT.get());
  }
}
