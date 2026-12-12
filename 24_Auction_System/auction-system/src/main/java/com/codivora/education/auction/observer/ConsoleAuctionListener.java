package com.codivora.education.auction.observer;

import com.codivora.education.auction.domain.Bid;

public final class ConsoleAuctionListener implements AuctionListener {
  @Override
  public void onOutbid(String auctionId, Bid previousHighest, Bid newHighest) {
    if (previousHighest.isReal()) {
      System.out.println(
          "    [notify] "
              + previousHighest.bidder().name()
              + " outbid on "
              + auctionId
              + " -> new price "
              + newHighest.amount()
              + " by "
              + newHighest.bidder().name());
    }
  }

  @Override
  public void onWon(String auctionId, Bid winner) {
    System.out.println(
        "    [notify] "
            + auctionId
            + " WON by "
            + winner.bidder().name()
            + " at "
            + winner.amount());
  }

  @Override
  public void onUnsold(String auctionId, Bid highest) {
    System.out.println("    [notify] " + auctionId + " closed UNSOLD");
  }
}
