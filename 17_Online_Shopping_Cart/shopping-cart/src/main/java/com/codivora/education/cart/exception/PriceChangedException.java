package com.codivora.education.cart.exception;

import com.codivora.education.cart.domain.PriceChange;
import java.util.List;

public class PriceChangedException extends RuntimeException {
  private final transient List<PriceChange> changes;

  public PriceChangedException(List<PriceChange> changes) {
    super("prices changed since add: " + changes.size() + " line(s) need re-confirmation");
    this.changes = List.copyOf(changes);
  }

  public List<PriceChange> changes() {
    return changes;
  }
}
