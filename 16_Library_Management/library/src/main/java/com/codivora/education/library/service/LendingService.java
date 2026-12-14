package com.codivora.education.library.service;

import com.codivora.education.library.catalog.Catalog;
import com.codivora.education.library.domain.Book;
import com.codivora.education.library.domain.BookCopy;
import com.codivora.education.library.domain.Loan;
import com.codivora.education.library.domain.Member;
import com.codivora.education.library.domain.Money;
import com.codivora.education.library.event.CopyReturnedEvent;
import com.codivora.education.library.event.ReturnEventPublisher;
import com.codivora.education.library.exception.MemberBlockedException;
import com.codivora.education.library.exception.NoCopyAvailableException;
import com.codivora.education.library.exception.RenewalRefusedException;
import com.codivora.education.library.fine.FineStrategy;
import com.codivora.education.library.repo.LoanRepository;
import com.codivora.education.library.repo.MemberRegistry;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public final class LendingService {
  private final Catalog catalog;
  private final MemberRegistry members;
  private final LoanRepository loans;
  private final LoanFactory loanFactory;
  private final FineStrategy fineStrategy;
  private final ReturnEventPublisher publisher;
  private final LendingPolicy policy;
  private final Clock clock;

  public LendingService(
      Catalog catalog,
      MemberRegistry members,
      LoanRepository loans,
      LoanFactory loanFactory,
      FineStrategy fineStrategy,
      ReturnEventPublisher publisher,
      LendingPolicy policy,
      Clock clock) {
    this.catalog = catalog;
    this.members = members;
    this.loans = loans;
    this.loanFactory = loanFactory;
    this.fineStrategy = fineStrategy;
    this.publisher = publisher;
    this.policy = policy;
    this.clock = clock;
  }

  public Loan checkout(String memberId, String isbn) {
    Member member = members.find(memberId);
    if (!member.account().canBorrow()) {
      throw new MemberBlockedException(
          "member " + memberId + " blocked: " + member.account().borrowBlockReason());
    }
    Book book = catalog.findByIsbn(isbn);
    BookCopy copy = claimAvailableCopy(book);
    LocalDate today = today();
    Loan loan = loanFactory.create(copy, memberId, today, today.plusDays(policy.loanPeriodDays()));
    loans.save(loan);
    member.account().addLoan(loan.loanId());
    return loan;
  }

  public ReturnReceipt returnLoan(String loanId, LocalDate returnedOn) {
    Loan loan = loans.find(loanId);
    if (loan.isReturned()) {
      throw new IllegalStateException("loan " + loanId + " already returned");
    }
    loan.markReturned(returnedOn);
    Member member = members.find(loan.memberId());
    Book book = catalog.findByIsbn(loan.isbn());
    BookCopy copy = catalog.findCopy(loan.barcode());
    member.account().removeLoan(loanId);

    Money fine = fineStrategy.compute(loan, returnedOn);
    if (fine.isPositive()) {
      member.account().addFine(fine);
    }

    Optional<String> notified;
    if (book.hasWaiters()) {
      String frontWaiter = book.pollNextWaiter();
      copy.holdForReservation();
      notified = Optional.of(frontWaiter);
    } else {
      copy.returnToShelf();
      notified = Optional.empty();
    }
    publisher.publish(
        new CopyReturnedEvent(book.title(), copy.barcode(), loan.memberId(), fine, notified));
    return new ReturnReceipt(loanId, fine, notified);
  }

  public int reserve(String memberId, String isbn) {
    members.find(memberId);
    return catalog.findByIsbn(isbn).reserve(memberId);
  }

  public LocalDate renew(String loanId) {
    Loan loan = loans.find(loanId);
    Book book = catalog.findByIsbn(loan.isbn());
    if (book.hasWaiters()) {
      throw new RenewalRefusedException(
          "cannot renew: members are waiting for '" + book.title() + "'");
    }
    if (loan.renewals() >= policy.renewLimit()) {
      throw new RenewalRefusedException(
          "cannot renew: renew limit " + policy.renewLimit() + " reached");
    }
    loan.renewTo(loan.dueOn().plusDays(policy.loanPeriodDays()));
    return loan.dueOn();
  }

  public Money markLost(String loanId) {
    Loan loan = loans.find(loanId);
    BookCopy copy = catalog.findCopy(loan.barcode());
    Member member = members.find(loan.memberId());
    copy.markLost();
    member.account().removeLoan(loanId);
    member.account().addFine(policy.replacementCharge());
    loan.markReturned(today());
    return policy.replacementCharge();
  }

  public LocalDate today() {
    return LocalDate.now(clock);
  }

  private BookCopy claimAvailableCopy(Book book) {
    return book.copies().stream()
        .filter(BookCopy::claim)
        .findFirst()
        .orElseThrow(
            () ->
                new NoCopyAvailableException(
                    "all copies of '" + book.title() + "' are out; reserve to join the queue"));
  }
}
