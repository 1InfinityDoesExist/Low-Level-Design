package com.codivora.education.paymentgw.controller;

import com.codivora.education.paymentgw.domain.Money;
import com.codivora.education.paymentgw.domain.PaymentRequest;
import com.codivora.education.paymentgw.dto.ChargeRequest;
import com.codivora.education.paymentgw.dto.TransactionResponse;
import com.codivora.education.paymentgw.dto.WebhookRequest;
import com.codivora.education.paymentgw.service.PaymentGateway;
import com.codivora.education.paymentgw.webhook.WebhookEvent;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PaymentController {
  private final PaymentGateway gateway;

  public PaymentController(PaymentGateway gateway) {
    this.gateway = gateway;
  }

  @PostMapping("/payments")
  public ResponseEntity<TransactionResponse> charge(@Valid @RequestBody ChargeRequest request) {
    PaymentRequest paymentRequest = toPaymentRequest(request);
    TransactionResponse body = TransactionResponse.from(gateway.charge(paymentRequest));
    return ResponseEntity.status(HttpStatus.CREATED).body(body);
  }

  @PostMapping("/payments/{id}/capture")
  public TransactionResponse capture(@PathVariable String id) {
    return TransactionResponse.from(gateway.capture(id));
  }

  @PostMapping("/payments/{id}/refund")
  public TransactionResponse refund(@PathVariable String id, @RequestParam BigDecimal amount) {
    return TransactionResponse.from(gateway.refund(id, Money.of(amount)));
  }

  @GetMapping("/payments/{id}")
  public TransactionResponse get(@PathVariable String id) {
    return TransactionResponse.from(gateway.transaction(id));
  }

  @PostMapping("/webhooks")
  public Map<String, String> webhook(@Valid @RequestBody WebhookRequest request) {
    String result =
        gateway.applyWebhook(
            new WebhookEvent(request.eventId(), request.type(), request.transactionId()));
    return Map.of("result", result);
  }

  private PaymentRequest toPaymentRequest(ChargeRequest request) {
    return new PaymentRequest(
        request.idempotencyKey(),
        request.merchantId(),
        Money.of(request.amount()),
        request.currency(),
        request.method(),
        request.methodToken());
  }
}
