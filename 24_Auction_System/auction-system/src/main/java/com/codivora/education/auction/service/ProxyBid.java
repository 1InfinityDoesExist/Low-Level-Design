package com.codivora.education.auction.service;

import com.codivora.education.auction.domain.Bidder;
import com.codivora.education.auction.domain.Money;

public record ProxyBid(Bidder bidder, Money max) {}
