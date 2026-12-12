package com.codivora.education.library.fine;

import com.codivora.education.library.domain.Loan;
import com.codivora.education.library.domain.Money;
import java.time.LocalDate;

public final class FlatPerDayFineStrategy implements FineStrategy {
  private final long ratePerDay;

  public FlatPerDayFineStrategy(long ratePerDay) {
    this.ratePerDay = ratePerDay;
  }

  @Override
  public Money compute(Loan loan, LocalDate returnedOn) {
    return Money.rupees(loan.daysLate(returnedOn) * ratePerDay);
  }

  @Override
  public String label() {
    return "flat-per-day(" + ratePerDay + ")";
  }
}
