package com.codivora.education.library.config;

import com.codivora.education.library.catalog.Catalog;
import com.codivora.education.library.domain.Account;
import com.codivora.education.library.domain.Book;
import com.codivora.education.library.domain.BookCopy;
import com.codivora.education.library.domain.Member;
import com.codivora.education.library.domain.Money;
import com.codivora.education.library.repo.MemberRegistry;
import java.util.List;
import java.util.stream.IntStream;

public final class LibrarySeeder {
  private LibrarySeeder() {}

  public static void seed(Catalog catalog, MemberRegistry members) {
    addTitle(catalog, "9780132350884", "Clean Code", List.of("Robert C. Martin"), "Software", 3);
    addTitle(
        catalog, "9780134494166", "Clean Architecture", List.of("Robert C. Martin"), "Software", 2);
    addTitle(catalog, "9780134685991", "Effective Java", List.of("Joshua Bloch"), "Software", 1);
    members.register(new Member("m-priya", "Priya", newAccount()));
    members.register(new Member("m-raj", "Raj", newAccount()));
    members.register(new Member("m-sara", "Sara", newAccount()));
    members.register(new Member("m-anita", "Anita", newAccount()));
  }

  private static void addTitle(
      Catalog catalog,
      String isbn,
      String title,
      List<String> authors,
      String subject,
      int copies) {
    catalog.addBook(new Book(isbn, title, authors, subject));
    IntStream.rangeClosed(1, copies)
        .forEach(i -> catalog.addCopy(new BookCopy(isbn + "-c" + i, isbn)));
  }

  private static Account newAccount() {
    return new Account(3, Money.rupees(200));
  }
}
