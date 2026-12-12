package com.codivora.education.ridesharing.exception;

public class NoDriverAvailableException extends RuntimeException {
  public NoDriverAvailableException(String message) {
    super(message);
  }
}
