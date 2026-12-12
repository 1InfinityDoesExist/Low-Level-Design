package com.codivora.education.cart.domain;

public record PriceChange(String productId, Money snapshotPrice, Money currentPrice) {}
