package com.codivora.education.auction.service;

import com.codivora.education.auction.domain.Auction;
import com.codivora.education.auction.domain.Bid;
import com.codivora.education.auction.domain.BidResult;
import com.codivora.education.auction.domain.Bidder;
import com.codivora.education.auction.domain.Money;
import com.codivora.education.auction.scheduler.AuctionCloser;
import com.codivora.education.auction.strategy.BiddingStrategy;
import com.codivora.education.auction.strategy.EnglishAscendingStrategy;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

public final class AuctionService {
  private final Map<String, Auction> auctions = new ConcurrentHashMap<>();
  private final Map<String, List<ProxyBid>> proxies = new ConcurrentHashMap<>();
  private final AuctionCloser closer = new AuctionCloser();
  private final AtomicLong sequence = new AtomicLong();
  private final BiddingStrategy strategy;

  public AuctionService() {
    this(new EnglishAscendingStrategy());
  }

  public AuctionService(BiddingStrategy strategy) {
    this.strategy = strategy;
  }

  public Auction createAuction(
      String item, String sellerId, Money startPrice, Money minIncrement, Instant endTime) {
    String id = "auc-" + sequence.incrementAndGet();
    Auction auction = new Auction(id, item, sellerId, startPrice, minIncrement, endTime, strategy);
    auction.setRescheduleHook(() -> closer.reschedule(auction));
    auction.start();
    auctions.put(id, auction);
    proxies.put(id, new CopyOnWriteArrayList<>());
    closer.schedule(auction);
    return auction;
  }

  public Auction auction(String auctionId) {
    Auction auction = auctions.get(auctionId);
    if (auction == null) {
      throw new IllegalArgumentException("no auction " + auctionId);
    }
    return auction;
  }

  public BidResult placeBid(String auctionId, Bidder bidder, Money amount) {
    return placeBid(auctionId, bidder, amount, Instant.now());
  }

  public BidResult placeBid(String auctionId, Bidder bidder, Money amount, Instant now) {
    Auction auction = auction(auctionId);
    BidResult result = auction.placeBid(bidder, amount, now);
    if (result == BidResult.ACCEPTED) {
      runProxyDuel(auction);
    }
    return result;
  }

  public void registerProxy(String auctionId, Bidder bidder, Money max) {
    Auction auction = auction(auctionId);
    proxies.get(auctionId).add(new ProxyBid(bidder, max));
    runProxyDuel(auction);
  }

  public boolean buyNow(String auctionId, Bidder bidder) {
    Auction auction = auction(auctionId);
    boolean bought = auction.buyNow(bidder, Instant.now());
    if (bought) {
      closer.cancel(auctionId);
    }
    return bought;
  }

  public boolean closeNow(String auctionId) {
    boolean closed = auction(auctionId).close();
    closer.cancel(auctionId);
    return closed;
  }

  public void shutdown() {
    closer.shutdown();
  }

  private void runProxyDuel(Auction auction) {
    List<ProxyBid> registered = proxies.get(auction.id());
    if (registered == null || registered.isEmpty()) {
      return;
    }
    boolean progressed = true;
    while (progressed) {
      progressed = false;
      Bid current = auction.highest();
      Money target = current.amount().plus(auction.minIncrement());
      for (ProxyBid proxy : registered) {
        if (proxy.bidder().equals(current.bidder())) {
          continue;
        }
        if (!proxy.max().isAtLeast(target)) {
          continue;
        }
        if (auction.placeBid(proxy.bidder(), target) == BidResult.ACCEPTED) {
          progressed = true;
          break;
        }
      }
    }
  }
}
