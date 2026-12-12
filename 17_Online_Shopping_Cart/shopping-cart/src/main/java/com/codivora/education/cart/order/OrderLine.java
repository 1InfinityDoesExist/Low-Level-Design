package com.codivora.education.cart.order;

import com.codivora.education.cart.domain.Money;

public record OrderLine(
    String productId, String name, int quantity, Money unitPrice, Money lineTotal) {}
