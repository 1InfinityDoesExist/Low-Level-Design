package com.codivora.education.auction.strategy;

import com.codivora.education.auction.domain.Bid;
import com.codivora.education.auction.domain.Money;

public final class EnglishAscendingStrategy implements BiddingStrategy {
  @Override
  public boolean accepts(Bid candidate, Bid current, Money minIncrement) {
    return candidate.amount().isAtLeast(current.amount().plus(minIncrement));
  }

  @Override
  public String name() {
    return "english-ascending";
  }
}
