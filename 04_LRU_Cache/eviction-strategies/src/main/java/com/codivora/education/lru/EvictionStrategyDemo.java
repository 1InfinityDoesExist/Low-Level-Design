package com.codivora.education.lru;

import com.codivora.education.lru.policy.Cache;
import com.codivora.education.lru.policy.EvictionPolicy;
import com.codivora.education.lru.policy.FifoPolicy;
import com.codivora.education.lru.policy.LfuPolicy;
import com.codivora.education.lru.policy.LruPolicy;
import java.util.List;
import java.util.function.Supplier;

public final class EvictionStrategyDemo {
  private EvictionStrategyDemo() {}

  public static void main(String[] args) {
    List<Supplier<EvictionPolicy<Integer>>> policies =
        List.of(LruPolicy::new, FifoPolicy::new, LfuPolicy::new);

    section("1. Same access pattern, one-line policy swap -> different victim (Strategy + DIP)");
    print("scenario: put1, put2, get1, put3 (capacity 2)");
    policies.forEach(factory -> runRecencyScenario(factory.get()));

    section("2. Frequency dimension: LFU protects the popular key where LRU drops it");
    print("scenario: put1, put2, get1, get1, get2, put3 (capacity 2)");
    policies.forEach(factory -> runFrequencyScenario(factory.get()));
  }

  private static void runRecencyScenario(EvictionPolicy<Integer> policy) {
    Cache<Integer, Integer> cache = new Cache<>(2, policy);
    cache.put(1, 10);
    cache.put(2, 20);
    cache.get(1);
    String evicted = cache.put(3, 30).map(String::valueOf).orElse("none");
    print(pad(policy.name()) + " evicted " + evicted + " -> keeps " + cache.keys());
  }

  private static void runFrequencyScenario(EvictionPolicy<Integer> policy) {
    Cache<Integer, Integer> cache = new Cache<>(2, policy);
    cache.put(1, 10);
    cache.put(2, 20);
    cache.get(1);
    cache.get(1);
    cache.get(2);
    String evicted = cache.put(3, 30).map(String::valueOf).orElse("none");
    print(pad(policy.name()) + " evicted " + evicted + " -> keeps " + cache.keys());
  }

  private static String pad(String name) {
    return String.format("%-4s", name);
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
