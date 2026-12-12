package com.codivora.education.vendingmachine.dto;

import java.util.List;

public record PurchaseResponse(
    String product, String change, List<String> changeCoins, String state, String balance) {}
