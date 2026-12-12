package com.codivora.education.library.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class Loan {
  private final String loanId;
  private final String barcode;
  private final String isbn;
  private final String memberId;
  private final LocalDate issuedOn;
  private LocalDate dueOn;
  private LocalDate returnedOn;
  private int renewals;

  public Loan(
      String loanId,
      String barcode,
      String isbn,
      String memberId,
      LocalDate issuedOn,
      LocalDate dueOn) {
    this.loanId = Objects.requireNonNull(loanId, "loanId");
    this.barcode = Objects.requireNonNull(barcode, "barcode");
    this.isbn = Objects.requireNonNull(isbn, "isbn");
    this.memberId = Objects.requireNonNull(memberId, "memberId");
    this.issuedOn = Objects.requireNonNull(issuedOn, "issuedOn");
    this.dueOn = Objects.requireNonNull(dueOn, "dueOn");
  }

  public String loanId() {
    return loanId;
  }

  public String barcode() {
    return barcode;
  }

  public String isbn() {
    return isbn;
  }

  public String memberId() {
    return memberId;
  }

  public LocalDate dueOn() {
    return dueOn;
  }

  public LocalDate returnedOn() {
    return returnedOn;
  }

  public int renewals() {
    return renewals;
  }

  public boolean isReturned() {
    return returnedOn != null;
  }

  public void markReturned(LocalDate on) {
    this.returnedOn = on;
  }

  public void renewTo(LocalDate newDueOn) {
    this.dueOn = newDueOn;
    this.renewals++;
  }

  public long daysLate(LocalDate on) {
    return Math.max(0L, ChronoUnit.DAYS.between(dueOn, on));
  }
}
