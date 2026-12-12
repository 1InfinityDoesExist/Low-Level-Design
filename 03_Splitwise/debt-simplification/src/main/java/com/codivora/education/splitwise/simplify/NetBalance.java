package com.codivora.education.splitwise.simplify;

import com.codivora.education.splitwise.money.Money;
import java.util.Objects;

public record NetBalance(String party, Money net) {
  public NetBalance {
    Objects.requireNonNull(party, "party");
    Objects.requireNonNull(net, "net");
  }

  public boolean owes() {
    return net.isNegative();
  }

  public boolean isOwed() {
    return net.isPositive();
  }
}
