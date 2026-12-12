package com.codivora.education.atm.validation;

public abstract class WithdrawalHandler {
  private WithdrawalHandler next;

  protected WithdrawalHandler linkTo(WithdrawalHandler downstream) {
    this.next = downstream;
    return downstream;
  }

  public final void validate(WithdrawalRequest request) {
    check(request);
    if (next != null) {
      next.validate(request);
    }
  }

  protected abstract void check(WithdrawalRequest request);

  public static WithdrawalHandler defaultChain() {
    WithdrawalHandler head = new DailyLimitHandler();
    head.linkTo(new SufficientFundsHandler()).linkTo(new CashAvailabilityHandler());
    return head;
  }
}
