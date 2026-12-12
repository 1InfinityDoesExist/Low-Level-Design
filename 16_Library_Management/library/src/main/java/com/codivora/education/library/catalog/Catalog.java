package com.codivora.education.library.catalog;

import com.codivora.education.library.domain.Book;
import com.codivora.education.library.domain.BookCopy;
import com.codivora.education.library.exception.BookNotFoundException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public final class Catalog {
  private final Map<String, Book> byIsbn = new ConcurrentHashMap<>();
  private final Map<String, BookCopy> byBarcode = new ConcurrentHashMap<>();
  private final Map<String, List<Book>> byAuthor = new ConcurrentHashMap<>();
  private final Map<String, List<Book>> byTitleWord = new ConcurrentHashMap<>();

  public void addBook(Book book) {
    byIsbn.put(book.isbn(), book);
    book.authors().forEach(author -> index(byAuthor, author, book));
    Arrays.stream(book.title().toLowerCase(Locale.ROOT).split("\\s+"))
        .forEach(word -> index(byTitleWord, word, book));
  }

  public void addCopy(BookCopy copy) {
    findByIsbn(copy.isbn()).addCopy(copy);
    byBarcode.put(copy.barcode(), copy);
  }

  public Book findByIsbn(String isbn) {
    Book book = byIsbn.get(isbn);
    if (book == null) {
      throw new BookNotFoundException("no catalog title with ISBN " + isbn);
    }
    return book;
  }

  public BookCopy findCopy(String barcode) {
    BookCopy copy = byBarcode.get(barcode);
    if (copy == null) {
      throw new BookNotFoundException("no copy with barcode " + barcode);
    }
    return copy;
  }

  public List<Book> searchByAuthor(String author) {
    return List.copyOf(byAuthor.getOrDefault(author.toLowerCase(Locale.ROOT), List.of()));
  }

  public List<Book> searchByTitleWord(String word) {
    return List.copyOf(byTitleWord.getOrDefault(word.toLowerCase(Locale.ROOT), List.of()));
  }

  private void index(Map<String, List<Book>> index, String key, Book book) {
    index.computeIfAbsent(key.toLowerCase(Locale.ROOT), unused -> new ArrayList<>()).add(book);
  }
}
