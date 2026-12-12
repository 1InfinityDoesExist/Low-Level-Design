package com.codivora.education.auction.observer;

import com.codivora.education.auction.domain.Bid;

public interface AuctionListener {
  void onOutbid(String auctionId, Bid previousHighest, Bid newHighest);

  void onWon(String auctionId, Bid winner);

  void onUnsold(String auctionId, Bid highest);
}
