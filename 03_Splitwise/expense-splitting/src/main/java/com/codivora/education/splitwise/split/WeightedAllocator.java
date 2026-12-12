package com.codivora.education.splitwise.split;

import java.util.Arrays;

public final class WeightedAllocator {
  private WeightedAllocator() {}

  public static long[] allocate(long total, long[] weights) {
    if (weights.length == 0) {
      throw new IllegalArgumentException("need at least one participant");
    }
    long weightSum = 0L;
    for (long weight : weights) {
      if (weight <= 0L) {
        throw new IllegalArgumentException("weights must be positive");
      }
      weightSum += weight;
    }

    long[] shares = new long[weights.length];
    long[] remainders = new long[weights.length];
    long allocated = 0L;
    for (int i = 0; i < weights.length; i++) {
      long numerator = total * weights[i];
      shares[i] = numerator / weightSum;
      remainders[i] = numerator % weightSum;
      allocated += shares[i];
    }

    long leftover = total - allocated;
    Integer[] order = new Integer[weights.length];
    for (int i = 0; i < order.length; i++) {
      order[i] = i;
    }
    Arrays.sort(
        order,
        (a, b) -> {
          int byRemainder = Long.compare(remainders[b], remainders[a]);
          return byRemainder != 0 ? byRemainder : Integer.compare(a, b);
        });
    for (int k = 0; k < leftover; k++) {
      shares[order[k]] += 1L;
    }
    return shares;
  }
}
