package com.codivora.education.library.domain;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public final class Book {
  private final String isbn;
  private final String title;
  private final List<String> authors;
  private final String subject;
  private final List<BookCopy> copies = new CopyOnWriteArrayList<>();
  private final Deque<String> reservationQueue = new ArrayDeque<>();

  public Book(String isbn, String title, List<String> authors, String subject) {
    this.isbn = Objects.requireNonNull(isbn, "isbn");
    this.title = Objects.requireNonNull(title, "title");
    this.authors = List.copyOf(authors);
    this.subject = Objects.requireNonNull(subject, "subject");
  }

  public String isbn() {
    return isbn;
  }

  public String title() {
    return title;
  }

  public List<String> authors() {
    return authors;
  }

  public String subject() {
    return subject;
  }

  public List<BookCopy> copies() {
    return List.copyOf(copies);
  }

  public void addCopy(BookCopy copy) {
    copies.add(copy);
  }

  public synchronized int reserve(String memberId) {
    if (!reservationQueue.contains(memberId)) {
      reservationQueue.addLast(memberId);
    }
    return positionOf(memberId);
  }

  public synchronized int positionOf(String memberId) {
    int position = 1;
    for (String waiting : reservationQueue) {
      if (waiting.equals(memberId)) {
        return position;
      }
      position++;
    }
    return -1;
  }

  public synchronized boolean hasWaiters() {
    return !reservationQueue.isEmpty();
  }

  public synchronized String pollNextWaiter() {
    return reservationQueue.pollFirst();
  }

  public synchronized int waitingCount() {
    return reservationQueue.size();
  }
}
