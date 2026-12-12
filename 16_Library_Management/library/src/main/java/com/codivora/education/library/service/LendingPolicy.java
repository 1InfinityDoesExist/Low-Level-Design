package com.codivora.education.library.service;

import com.codivora.education.library.domain.Money;

public record LendingPolicy(int loanPeriodDays, int renewLimit, Money replacementCharge) {}
