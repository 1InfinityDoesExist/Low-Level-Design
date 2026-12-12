package com.codivora.education.library.web.dto;

import com.codivora.education.library.domain.Book;
import com.codivora.education.library.domain.CopyStatus;
import java.util.List;

public record BookResponse(
    String isbn,
    String title,
    List<String> authors,
    String subject,
    int totalCopies,
    long availableCopies,
    int waiting) {
  public static BookResponse from(Book book) {
    long available =
        book.copies().stream().filter(copy -> copy.status() == CopyStatus.AVAILABLE).count();
    return new BookResponse(
        book.isbn(),
        book.title(),
        book.authors(),
        book.subject(),
        book.copies().size(),
        available,
        book.waitingCount());
  }
}
