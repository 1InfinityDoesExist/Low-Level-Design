package com.codivora.education.vendingmachine.dto;

import com.codivora.education.vendingmachine.domain.Denomination;
import jakarta.validation.constraints.NotNull;

public record InsertMoneyRequest(@NotNull Denomination denomination) {}
