package com.codivora.education.auction.strategy;

import com.codivora.education.auction.domain.Bid;
import com.codivora.education.auction.domain.Money;

public interface BiddingStrategy {
  boolean accepts(Bid candidate, Bid current, Money minIncrement);

  String name();
}
