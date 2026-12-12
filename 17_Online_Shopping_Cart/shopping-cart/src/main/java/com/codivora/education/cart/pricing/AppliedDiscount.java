package com.codivora.education.cart.pricing;

import com.codivora.education.cart.domain.Money;

public record AppliedDiscount(String code, Money amount) {}
