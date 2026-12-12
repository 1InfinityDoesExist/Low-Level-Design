package com.codivora.education.atm.validation;

import com.codivora.education.atm.exception.InsufficientFundsException;

public final class SufficientFundsHandler extends WithdrawalHandler {
  @Override
  protected void check(WithdrawalRequest request) {
    if (request.account().balance().isLessThan(request.amount())) {
      throw new InsufficientFundsException(
          "account balance "
              + request.account().balance()
              + " below requested "
              + request.amount());
    }
  }
}
