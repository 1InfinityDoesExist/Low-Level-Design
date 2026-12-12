package com.codivora.education.library.service;

import com.codivora.education.library.domain.Money;
import java.util.Optional;

public record ReturnReceipt(String loanId, Money fine, Optional<String> heldForMemberId) {}
