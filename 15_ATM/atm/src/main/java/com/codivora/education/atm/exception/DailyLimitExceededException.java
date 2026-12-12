package com.codivora.education.atm.exception;

public class DailyLimitExceededException extends AtmException {
  public DailyLimitExceededException(String message) {
    super(message);
  }
}
