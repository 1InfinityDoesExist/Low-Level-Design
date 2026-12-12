package com.codivora.education.paymentgw.service;

public record AuthResult(Kind kind, String providerRef, String message, int attempts) {
  public enum Kind {
    APPROVED,
    DECLINED,
    UNAVAILABLE
  }

  public static AuthResult approved(String providerRef, int attempts) {
    return new AuthResult(Kind.APPROVED, providerRef, "approved", attempts);
  }

  public static AuthResult declined(String message, int attempts) {
    return new AuthResult(Kind.DECLINED, null, message, attempts);
  }

  public static AuthResult unavailable(String message, int attempts) {
    return new AuthResult(Kind.UNAVAILABLE, null, message, attempts);
  }
}
