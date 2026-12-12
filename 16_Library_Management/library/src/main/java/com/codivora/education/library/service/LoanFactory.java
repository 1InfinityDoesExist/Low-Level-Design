package com.codivora.education.library.service;

import com.codivora.education.library.domain.BookCopy;
import com.codivora.education.library.domain.Loan;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Component;

@Component
public final class LoanFactory {
  private final AtomicLong sequence = new AtomicLong();

  public Loan create(BookCopy copy, String memberId, LocalDate issuedOn, LocalDate dueOn) {
    String loanId = "loan-" + sequence.incrementAndGet();
    return new Loan(loanId, copy.barcode(), copy.isbn(), memberId, issuedOn, dueOn);
  }
}
