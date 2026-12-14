package com.codivora.education.splitwise.split;

import java.util.Arrays;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public final class WeightedAllocator {
  private WeightedAllocator() {}

  public static long[] allocate(long total, long[] weights) {
    if (weights.length == 0) {
      throw new IllegalArgumentException("need at least one participant");
    }
    if (Arrays.stream(weights).anyMatch(weight -> weight <= 0L)) {
      throw new IllegalArgumentException("weights must be positive");
    }
    long weightSum = Arrays.stream(weights).sum();

    long[] shares = Arrays.stream(weights).map(weight -> total * weight / weightSum).toArray();
    long[] remainders = Arrays.stream(weights).map(weight -> total * weight % weightSum).toArray();
    long allocated = Arrays.stream(shares).sum();

    long leftover = total - allocated;
    Integer[] order = IntStream.range(0, weights.length).boxed().toArray(Integer[]::new);
    Arrays.sort(
        order,
        (a, b) -> {
          int byRemainder = Long.compare(remainders[b], remainders[a]);
          return byRemainder != 0 ? byRemainder : Integer.compare(a, b);
        });
    LongStream.range(0, leftover).forEach(k -> shares[order[(int) k]] += 1L);
    return shares;
  }
}
