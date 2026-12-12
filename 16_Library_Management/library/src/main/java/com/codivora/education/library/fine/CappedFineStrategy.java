package com.codivora.education.library.fine;

import com.codivora.education.library.domain.Loan;
import com.codivora.education.library.domain.Money;
import java.time.LocalDate;

public final class CappedFineStrategy implements FineStrategy {
  private final long ratePerDay;
  private final long graceDays;
  private final long capRupees;

  public CappedFineStrategy(long ratePerDay, long graceDays, long capRupees) {
    this.ratePerDay = ratePerDay;
    this.graceDays = graceDays;
    this.capRupees = capRupees;
  }

  @Override
  public Money compute(Loan loan, LocalDate returnedOn) {
    long chargeableDays = Math.max(0L, loan.daysLate(returnedOn) - graceDays);
    long fine = Math.min(chargeableDays * ratePerDay, capRupees);
    return Money.rupees(fine);
  }

  @Override
  public String label() {
    return "capped(rate=" + ratePerDay + ",grace=" + graceDays + ",cap=" + capRupees + ")";
  }
}
