package com.codivora.education.atm.validation;

import com.codivora.education.atm.domain.Money;
import com.codivora.education.atm.exception.DailyLimitExceededException;

public final class DailyLimitHandler extends WithdrawalHandler {
  @Override
  protected void check(WithdrawalRequest request) {
    Money projected = request.account().dailyWithdrawn().plus(request.amount());
    if (projected.isGreaterThan(request.dailyLimit())) {
      throw new DailyLimitExceededException(
          "daily withdrawal limit " + request.dailyLimit() + " exceeded");
    }
  }
}
