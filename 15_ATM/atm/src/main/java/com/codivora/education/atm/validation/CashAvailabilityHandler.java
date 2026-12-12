package com.codivora.education.atm.validation;

import com.codivora.education.atm.exception.InsufficientCashException;

public final class CashAvailabilityHandler extends WithdrawalHandler {
  @Override
  protected void check(WithdrawalRequest request) {
    if (request.dispenser().canDispense(request.amount()).isEmpty()) {
      throw new InsufficientCashException(
          "machine cannot make exact " + request.amount() + " from available notes");
    }
  }
}
