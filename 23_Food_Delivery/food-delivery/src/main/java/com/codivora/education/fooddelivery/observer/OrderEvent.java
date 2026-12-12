package com.codivora.education.fooddelivery.observer;

import com.codivora.education.fooddelivery.domain.OrderState;

public record OrderEvent(String orderId, OrderState state, String actor, String detail) {}
