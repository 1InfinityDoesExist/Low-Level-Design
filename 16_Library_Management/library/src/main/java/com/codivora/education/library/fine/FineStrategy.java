package com.codivora.education.library.fine;

import com.codivora.education.library.domain.Loan;
import com.codivora.education.library.domain.Money;
import java.time.LocalDate;

public interface FineStrategy {
  Money compute(Loan loan, LocalDate returnedOn);

  String label();
}
