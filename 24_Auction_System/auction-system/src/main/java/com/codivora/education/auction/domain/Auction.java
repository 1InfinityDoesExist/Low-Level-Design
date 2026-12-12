package com.codivora.education.auction.domain;

import com.codivora.education.auction.observer.AuctionListener;
import com.codivora.education.auction.strategy.BiddingStrategy;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

public final class Auction {
  private final String id;
  private final String item;
  private final String sellerId;
  private final Money startPrice;
  private final Money minIncrement;
  private final BiddingStrategy strategy;
  private final AtomicReference<AuctionStatus> status;
  private final AtomicReference<Bid> highest;
  private final List<Bid> history = new CopyOnWriteArrayList<>();
  private final List<AuctionListener> listeners = new CopyOnWriteArrayList<>();
  private volatile Instant endTime;
  private volatile Money reservePrice;
  private volatile Money buyNowPrice;
  private volatile Duration antiSnipeWindow = Duration.ZERO;
  private volatile Instant hardCapEndTime;
  private volatile Runnable rescheduleHook = () -> {};

  public Auction(
      String id,
      String item,
      String sellerId,
      Money startPrice,
      Money minIncrement,
      Instant endTime,
      BiddingStrategy strategy) {
    this.id = id;
    this.item = item;
    this.sellerId = sellerId;
    this.startPrice = startPrice;
    this.minIncrement = minIncrement;
    this.endTime = endTime;
    this.strategy = strategy;
    this.status = new AtomicReference<>(AuctionStatus.CREATED);
    this.highest = new AtomicReference<>(Bid.floor(startPrice));
  }

  public String id() {
    return id;
  }

  public String item() {
    return item;
  }

  public AuctionStatus status() {
    return status.get();
  }

  public Bid highest() {
    return highest.get();
  }

  public Instant endTime() {
    return endTime;
  }

  public Money minIncrement() {
    return minIncrement;
  }

  public List<Bid> history() {
    return List.copyOf(history);
  }

  public void addListener(AuctionListener listener) {
    listeners.add(listener);
  }

  public void setReservePrice(Money reserve) {
    this.reservePrice = reserve;
  }

  public void setBuyNowPrice(Money price) {
    this.buyNowPrice = price;
  }

  public void enableAntiSnipe(Duration window, Instant hardCap) {
    this.antiSnipeWindow = window;
    this.hardCapEndTime = hardCap;
  }

  public void setRescheduleHook(Runnable hook) {
    this.rescheduleHook = hook;
  }

  public boolean start() {
    return status.compareAndSet(AuctionStatus.CREATED, AuctionStatus.ACTIVE);
  }

  public BidResult placeBid(Bidder bidder, Money amount) {
    return placeBid(bidder, amount, Instant.now());
  }

  public BidResult placeBid(Bidder bidder, Money amount, Instant now) {
    if (bidder.id().equals(sellerId)) {
      return BidResult.SELLER_BID;
    }
    if (status.get() != AuctionStatus.ACTIVE) {
      return BidResult.NOT_ACTIVE;
    }
    if (now.isAfter(endTime)) {
      return BidResult.TOO_LATE;
    }
    Bid bid = new Bid(bidder, amount, now);
    while (true) {
      Bid current = highest.get();
      if (!strategy.accepts(bid, current, minIncrement)) {
        return BidResult.TOO_LOW;
      }
      if (status.get() != AuctionStatus.ACTIVE) {
        return BidResult.NOT_ACTIVE;
      }
      if (highest.compareAndSet(current, bid)) {
        history.add(bid);
        maybeExtend(now);
        notifyOutbid(current, bid);
        return BidResult.ACCEPTED;
      }
    }
  }

  public boolean buyNow(Bidder bidder, Instant now) {
    if (buyNowPrice == null) {
      return false;
    }
    if (!status.compareAndSet(AuctionStatus.ACTIVE, AuctionStatus.ENDED_SOLD)) {
      return false;
    }
    Bid winning = new Bid(bidder, buyNowPrice, now);
    highest.set(winning);
    history.add(winning);
    notifyWon(winning);
    return true;
  }

  public boolean close() {
    Bid top = highest.get();
    boolean sold = top.isReal() && (reservePrice == null || top.amount().isAtLeast(reservePrice));
    AuctionStatus target = sold ? AuctionStatus.ENDED_SOLD : AuctionStatus.ENDED_UNSOLD;
    if (!status.compareAndSet(AuctionStatus.ACTIVE, target)) {
      return false;
    }
    if (sold) {
      notifyWon(top);
    } else {
      notifyUnsold(top);
    }
    return true;
  }

  public boolean cancel() {
    AuctionStatus current = status.get();
    if (current != AuctionStatus.CREATED && current != AuctionStatus.ACTIVE) {
      return false;
    }
    return status.compareAndSet(current, AuctionStatus.CANCELLED);
  }

  public Optional<Bidder> winner() {
    if (status.get() == AuctionStatus.ENDED_SOLD) {
      return Optional.of(highest.get().bidder());
    }
    return Optional.empty();
  }

  private void maybeExtend(Instant now) {
    if (antiSnipeWindow.isZero()) {
      return;
    }
    if (Duration.between(now, endTime).compareTo(antiSnipeWindow) > 0) {
      return;
    }
    Instant proposed = now.plus(antiSnipeWindow);
    if (hardCapEndTime != null && proposed.isAfter(hardCapEndTime)) {
      proposed = hardCapEndTime;
    }
    if (proposed.isAfter(endTime)) {
      endTime = proposed;
      rescheduleHook.run();
    }
  }

  private void notifyOutbid(Bid previous, Bid newHighest) {
    listeners.forEach(listener -> listener.onOutbid(id, previous, newHighest));
  }

  private void notifyWon(Bid winner) {
    listeners.forEach(listener -> listener.onWon(id, winner));
  }

  private void notifyUnsold(Bid highestBid) {
    listeners.forEach(listener -> listener.onUnsold(id, highestBid));
  }
}
