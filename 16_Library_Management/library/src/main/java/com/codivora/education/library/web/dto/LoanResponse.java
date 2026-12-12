package com.codivora.education.library.web.dto;

import com.codivora.education.library.domain.Loan;
import java.time.LocalDate;

public record LoanResponse(
    String loanId, String barcode, String isbn, String memberId, LocalDate dueOn) {
  public static LoanResponse from(Loan loan) {
    return new LoanResponse(
        loan.loanId(), loan.barcode(), loan.isbn(), loan.memberId(), loan.dueOn());
  }
}
