package com.codivora.education.library.domain;

import com.codivora.education.library.exception.IllegalCopyTransitionException;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

public final class BookCopy {
  private final String barcode;
  private final String isbn;
  private final AtomicReference<CopyStatus> status = new AtomicReference<>(CopyStatus.AVAILABLE);

  public BookCopy(String barcode, String isbn) {
    this.barcode = Objects.requireNonNull(barcode, "barcode");
    this.isbn = Objects.requireNonNull(isbn, "isbn");
  }

  public String barcode() {
    return barcode;
  }

  public String isbn() {
    return isbn;
  }

  public CopyStatus status() {
    return status.get();
  }

  public boolean claim() {
    return status.compareAndSet(CopyStatus.AVAILABLE, CopyStatus.LOANED);
  }

  public void holdForReservation() {
    if (!status.compareAndSet(CopyStatus.LOANED, CopyStatus.RESERVED)) {
      throw new IllegalCopyTransitionException(
          "copy " + barcode + " cannot go " + status.get() + " -> RESERVED");
    }
  }

  public boolean collectReservation() {
    return status.compareAndSet(CopyStatus.RESERVED, CopyStatus.LOANED);
  }

  public void returnToShelf() {
    CopyStatus previous = status.getAndSet(CopyStatus.AVAILABLE);
    if (previous == CopyStatus.LOST) {
      status.set(CopyStatus.LOST);
      throw new IllegalCopyTransitionException("copy " + barcode + " is LOST, cannot shelve");
    }
  }

  public void markLost() {
    CopyStatus previous = status.getAndSet(CopyStatus.LOST);
    if (previous == CopyStatus.LOST) {
      throw new IllegalCopyTransitionException("copy " + barcode + " already LOST");
    }
  }
}
