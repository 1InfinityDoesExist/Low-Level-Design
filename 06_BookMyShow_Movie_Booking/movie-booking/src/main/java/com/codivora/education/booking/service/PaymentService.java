package com.codivora.education.booking.service;

import com.codivora.education.booking.domain.Payment;
import com.codivora.education.booking.domain.PaymentMode;
import com.codivora.education.booking.domain.PaymentStatus;
import com.codivora.education.booking.exception.PaymentDeclinedException;
import com.codivora.education.booking.payment.PaymentFactory;
import com.codivora.education.booking.payment.PaymentResult;
import com.codivora.education.booking.payment.PaymentStrategy;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {
  private final PaymentFactory paymentFactory;

  public PaymentService(PaymentFactory paymentFactory) {
    this.paymentFactory = paymentFactory;
  }

  public Payment pay(String bookingId, PaymentMode mode, BigDecimal amount) {
    PaymentStrategy strategy = paymentFactory.create(mode);
    PaymentResult result = strategy.charge(bookingId, amount);
    if (!result.approved()) {
      throw new PaymentDeclinedException(result.reason());
    }
    return new Payment(
        "pay-" + UUID.randomUUID(), bookingId, amount, mode, PaymentStatus.SUCCESS, result.txnId());
  }

  public Payment refund(Payment payment) {
    PaymentStrategy strategy = paymentFactory.create(payment.mode());
    strategy.refund(payment.txnId(), payment.amount());
    return new Payment(
        payment.id(),
        payment.bookingId(),
        payment.amount(),
        payment.mode(),
        PaymentStatus.REFUNDED,
        payment.txnId());
  }
}
