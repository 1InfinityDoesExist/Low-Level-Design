package com.codivora.education.library.web;

import com.codivora.education.library.catalog.Catalog;
import com.codivora.education.library.domain.Book;
import com.codivora.education.library.domain.Loan;
import com.codivora.education.library.repo.MemberRegistry;
import com.codivora.education.library.service.LendingService;
import com.codivora.education.library.service.ReturnReceipt;
import com.codivora.education.library.web.dto.BookResponse;
import com.codivora.education.library.web.dto.CheckoutRequest;
import com.codivora.education.library.web.dto.LoanResponse;
import com.codivora.education.library.web.dto.LostResponse;
import com.codivora.education.library.web.dto.MemberResponse;
import com.codivora.education.library.web.dto.RenewResponse;
import com.codivora.education.library.web.dto.ReservationResponse;
import com.codivora.education.library.web.dto.ReserveRequest;
import com.codivora.education.library.web.dto.ReturnRequest;
import com.codivora.education.library.web.dto.ReturnResponse;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/library")
public class LibraryController {
  private final LendingService lending;
  private final Catalog catalog;
  private final MemberRegistry members;

  public LibraryController(LendingService lending, Catalog catalog, MemberRegistry members) {
    this.lending = lending;
    this.catalog = catalog;
    this.members = members;
  }

  @PostMapping("/checkout")
  public ResponseEntity<LoanResponse> checkout(@Valid @RequestBody CheckoutRequest request) {
    Loan loan = lending.checkout(request.memberId(), request.isbn());
    return ResponseEntity.status(HttpStatus.CREATED).body(LoanResponse.from(loan));
  }

  @PostMapping("/return")
  public ReturnResponse returnLoan(@Valid @RequestBody ReturnRequest request) {
    LocalDate returnedOn = request.returnedOn() != null ? request.returnedOn() : lending.today();
    ReturnReceipt receipt = lending.returnLoan(request.loanId(), returnedOn);
    return ReturnResponse.from(receipt);
  }

  @PostMapping("/reserve")
  public ReservationResponse reserve(@Valid @RequestBody ReserveRequest request) {
    int position = lending.reserve(request.memberId(), request.isbn());
    return new ReservationResponse(request.isbn(), request.memberId(), position);
  }

  @PostMapping("/renew/{loanId}")
  public RenewResponse renew(@PathVariable String loanId) {
    return new RenewResponse(loanId, lending.renew(loanId));
  }

  @PostMapping("/lost/{loanId}")
  public LostResponse markLost(@PathVariable String loanId) {
    return new LostResponse(loanId, lending.markLost(loanId).toString());
  }

  @GetMapping("/search")
  public List<BookResponse> search(
      @RequestParam(required = false) String author, @RequestParam(required = false) String title) {
    List<Book> books =
        author != null ? catalog.searchByAuthor(author) : catalog.searchByTitleWord(title);
    return books.stream().map(BookResponse::from).toList();
  }

  @GetMapping("/members/{id}")
  public MemberResponse member(@PathVariable String id) {
    return MemberResponse.from(members.find(id));
  }
}
