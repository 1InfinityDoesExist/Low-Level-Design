package com.codivora.education.library.web;

import com.codivora.education.library.exception.BookNotFoundException;
import com.codivora.education.library.exception.IllegalCopyTransitionException;
import com.codivora.education.library.exception.LoanNotFoundException;
import com.codivora.education.library.exception.MemberBlockedException;
import com.codivora.education.library.exception.MemberNotFoundException;
import com.codivora.education.library.exception.NoCopyAvailableException;
import com.codivora.education.library.exception.RenewalRefusedException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class LibraryExceptionHandler {
  @ExceptionHandler({
    BookNotFoundException.class,
    MemberNotFoundException.class,
    LoanNotFoundException.class
  })
  public ResponseEntity<Map<String, String>> notFound(RuntimeException exception) {
    return body(HttpStatus.NOT_FOUND, "not_found", exception.getMessage());
  }

  @ExceptionHandler({
    MemberBlockedException.class,
    NoCopyAvailableException.class,
    RenewalRefusedException.class,
    IllegalCopyTransitionException.class
  })
  public ResponseEntity<Map<String, String>> conflict(RuntimeException exception) {
    return body(HttpStatus.CONFLICT, "conflict", exception.getMessage());
  }

  @ExceptionHandler({IllegalStateException.class, IllegalArgumentException.class})
  public ResponseEntity<Map<String, String>> badRequest(RuntimeException exception) {
    return body(HttpStatus.BAD_REQUEST, "bad_request", exception.getMessage());
  }

  private ResponseEntity<Map<String, String>> body(HttpStatus status, String error, String reason) {
    return ResponseEntity.status(status).body(Map.of("error", error, "reason", reason));
  }
}
