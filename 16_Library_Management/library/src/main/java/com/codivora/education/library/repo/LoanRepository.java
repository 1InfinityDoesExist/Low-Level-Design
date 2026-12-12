package com.codivora.education.library.repo;

import com.codivora.education.library.domain.Loan;
import com.codivora.education.library.exception.LoanNotFoundException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public final class LoanRepository {
  private final Map<String, Loan> loans = new ConcurrentHashMap<>();

  public void save(Loan loan) {
    loans.put(loan.loanId(), loan);
  }

  public Loan find(String loanId) {
    Loan loan = loans.get(loanId);
    if (loan == null) {
      throw new LoanNotFoundException("no loan with id " + loanId);
    }
    return loan;
  }
}
