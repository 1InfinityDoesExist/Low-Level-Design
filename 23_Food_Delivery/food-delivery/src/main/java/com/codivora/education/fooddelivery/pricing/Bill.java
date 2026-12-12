package com.codivora.education.fooddelivery.pricing;

import com.codivora.education.fooddelivery.domain.Money;

public record Bill(
    Money itemsTotal, Money deliveryFee, double surgeMultiplier, Money tax, Money total) {}
