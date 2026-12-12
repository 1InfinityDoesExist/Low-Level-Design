package com.codivora.education.booking.payment;

public record PaymentResult(boolean approved, String txnId, String reason) {
  public static PaymentResult approved(String txnId) {
    return new PaymentResult(true, txnId, "approved");
  }

  public static PaymentResult declined(String reason) {
    return new PaymentResult(false, null, reason);
  }
}
