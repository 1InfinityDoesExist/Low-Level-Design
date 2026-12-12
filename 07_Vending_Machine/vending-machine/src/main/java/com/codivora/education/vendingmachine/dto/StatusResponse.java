package com.codivora.education.vendingmachine.dto;

import java.util.Map;

public record StatusResponse(
    String state, String balance, Map<String, Integer> inventory, Map<String, Integer> coinBank) {}
