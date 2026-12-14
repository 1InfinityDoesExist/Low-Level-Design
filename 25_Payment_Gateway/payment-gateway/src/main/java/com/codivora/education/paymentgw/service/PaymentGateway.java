package com.codivora.education.paymentgw.service;

import com.codivora.education.paymentgw.domain.Money;
import com.codivora.education.paymentgw.domain.PaymentRequest;
import com.codivora.education.paymentgw.domain.Transaction;
import com.codivora.education.paymentgw.domain.TransactionState;
import com.codivora.education.paymentgw.exception.IllegalTransactionStateException;
import com.codivora.education.paymentgw.exception.RefundNotAllowedException;
import com.codivora.education.paymentgw.exception.TransactionNotFoundException;
import com.codivora.education.paymentgw.idempotency.IdempotencyStore;
import com.codivora.education.paymentgw.ledger.Ledger;
import com.codivora.education.paymentgw.provider.PaymentProvider;
import com.codivora.education.paymentgw.provider.ProviderOutcome;
import com.codivora.education.paymentgw.provider.ProviderRequest;
import com.codivora.education.paymentgw.provider.ProviderResponse;
import com.codivora.education.paymentgw.provider.ProviderTimeoutException;
import com.codivora.education.paymentgw.retry.RetryPolicy;
import com.codivora.education.paymentgw.routing.ProcessorRouter;
import com.codivora.education.paymentgw.webhook.WebhookEvent;
import com.codivora.education.paymentgw.webhook.WebhookHandler;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;

@Service
public class PaymentGateway {
  private final ProcessorRouter router;
  private final IdempotencyStore idempotencyStore;
  private final Ledger ledger;
  private final RetryPolicy retryPolicy;
  private final WebhookHandler webhookHandler;
  private final Map<String, Transaction> transactions = new ConcurrentHashMap<>();
  private final AtomicLong sequence = new AtomicLong();
  private final Map<ProviderOutcome, BiFunction<ProviderResponse, Integer, Optional<AuthResult>>>
      outcomeHandlers = new EnumMap<>(ProviderOutcome.class);

  public PaymentGateway(
      ProcessorRouter router,
      IdempotencyStore idempotencyStore,
      Ledger ledger,
      RetryPolicy retryPolicy,
      WebhookHandler webhookHandler) {
    this.router = router;
    this.idempotencyStore = idempotencyStore;
    this.ledger = ledger;
    this.retryPolicy = retryPolicy;
    this.webhookHandler = webhookHandler;
    outcomeHandlers.put(
        ProviderOutcome.APPROVED,
        (response, attempt) -> Optional.of(AuthResult.approved(response.providerRef(), attempt)));
    outcomeHandlers.put(
        ProviderOutcome.DECLINED,
        (response, attempt) -> Optional.of(AuthResult.declined(response.message(), attempt)));
    outcomeHandlers.put(ProviderOutcome.ERROR, this::retryOrUnavailable);
  }

  private Optional<AuthResult> retryOrUnavailable(ProviderResponse response, int attempt) {
    if (attempt < retryPolicy.maxAttempts()) {
      retryPolicy.backoff(attempt);
      return Optional.empty();
    }
    return Optional.of(AuthResult.unavailable(response.message(), attempt));
  }

  public Transaction authorize(PaymentRequest request) {
    if (!idempotencyStore.tryInsert(request.idempotencyKey())) {
      return idempotencyStore
          .storedResult(request.idempotencyKey())
          .orElseThrow(
              () ->
                  new IllegalStateException(
                      "duplicate request still in flight for key " + request.idempotencyKey()));
    }
    Transaction txn = new Transaction("txn-" + sequence.incrementAndGet(), request);
    transactions.put(txn.id(), txn);
    ledger.record(txn.id(), null, TransactionState.INITIATED, txn.amount(), "initiated");

    List<PaymentProvider> candidates = router.route(request.method());
    if (candidates.isEmpty()) {
      return finishFailed(txn, "no processor supports " + request.method());
    }
    move(txn, TransactionState.PROCESSING, "routing to processor");

    ProviderRequest providerRequest =
        new ProviderRequest(
            request.idempotencyKey(),
            request.amount(),
            request.currency(),
            request.method(),
            request.methodToken());
    int totalAttempts = 0;
    for (PaymentProvider provider : candidates) {
      AuthResult result = attemptAuthorize(provider, providerRequest);
      totalAttempts += result.attempts();
      if (result.kind() == AuthResult.Kind.APPROVED) {
        txn.recordProvider(provider.name(), result.providerRef());
        txn.recordAttempts(totalAttempts);
        move(txn, TransactionState.AUTHORIZED, "authorized by " + provider.name());
        idempotencyStore.saveResult(request.idempotencyKey(), txn);
        return txn;
      }
      if (result.kind() == AuthResult.Kind.DECLINED) {
        txn.recordProvider(provider.name(), null);
        txn.recordAttempts(totalAttempts);
        return finishFailed(txn, "declined: " + result.message());
      }
    }
    txn.recordAttempts(totalAttempts);
    return finishFailed(txn, "all processors unavailable");
  }

  public Transaction charge(PaymentRequest request) {
    Transaction txn = authorize(request);
    if (txn.state() == TransactionState.AUTHORIZED) {
      capture(txn.id());
    }
    return transaction(txn.id());
  }

  public Transaction capture(String transactionId) {
    Transaction txn = transaction(transactionId);
    PaymentProvider provider =
        router.provider(
            txn.providerName()
                .orElseThrow(() -> new IllegalStateException("transaction has no provider yet")));
    ProviderResponse response = provider.capture(txn.providerRef().orElseThrow(), txn.amount());
    if (response.outcome() != ProviderOutcome.APPROVED) {
      return finishFailed(txn, "capture failed: " + response.message());
    }
    move(txn, TransactionState.CAPTURED, "captured by " + provider.name());
    return txn;
  }

  public Transaction refund(String transactionId, Money amount) {
    Transaction txn = transaction(transactionId);
    if (txn.state() != TransactionState.CAPTURED) {
      throw new RefundNotAllowedException(
          "only a CAPTURED transaction can be refunded, was " + txn.state());
    }
    Money remaining = txn.amount().minus(txn.refunded());
    if (amount.isGreaterThan(remaining)) {
      throw new RefundNotAllowedException("refund " + amount + " exceeds remaining " + remaining);
    }
    PaymentProvider provider = router.provider(txn.providerName().orElseThrow());
    provider.refund(txn.providerRef().orElseThrow(), amount);
    txn.addRefund(amount);
    ledger.record(
        txn.id(), TransactionState.CAPTURED, TransactionState.CAPTURED, amount, "refund " + amount);
    if (!txn.amount().minus(txn.refunded()).isGreaterThan(Money.ofRupees(0))) {
      move(txn, TransactionState.REFUNDED, "fully refunded");
    }
    return txn;
  }

  public String applyWebhook(WebhookEvent event) {
    Transaction txn = transaction(event.transactionId());
    return webhookHandler.apply(event, txn, ledger);
  }

  public Transaction transaction(String transactionId) {
    Transaction txn = transactions.get(transactionId);
    if (txn == null) {
      throw new TransactionNotFoundException(transactionId);
    }
    return txn;
  }

  public Ledger ledger() {
    return ledger;
  }

  private AuthResult attemptAuthorize(PaymentProvider provider, ProviderRequest request) {
    int maxAttempts = retryPolicy.maxAttempts();
    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
      try {
        ProviderResponse response = provider.authorize(request);
        Optional<AuthResult> settled =
            outcomeHandlers.get(response.outcome()).apply(response, attempt);
        if (settled.isPresent()) {
          return settled.get();
        }
      } catch (ProviderTimeoutException timeout) {
        ProviderResponse verified = provider.status(request.idempotencyKey());
        if (verified.outcome() == ProviderOutcome.APPROVED) {
          return AuthResult.approved(verified.providerRef(), attempt);
        }
        if (attempt < maxAttempts) {
          retryPolicy.backoff(attempt);
          continue;
        }
        return AuthResult.unavailable("timeout unresolved", attempt);
      }
    }
    return AuthResult.unavailable("attempts exhausted", maxAttempts);
  }

  private void move(Transaction txn, TransactionState next, String detail) {
    TransactionState from = txn.state();
    if (!txn.transitionTo(next)) {
      throw new IllegalTransactionStateException(txn.id(), from, next);
    }
    ledger.record(txn.id(), from, next, txn.amount(), detail);
  }

  private Transaction finishFailed(Transaction txn, String reason) {
    txn.recordFailure(reason);
    TransactionState from = txn.state();
    if (txn.transitionTo(TransactionState.FAILED)) {
      ledger.record(txn.id(), from, TransactionState.FAILED, txn.amount(), reason);
    }
    idempotencyStore.saveResult(txn.request().idempotencyKey(), txn);
    return txn;
  }
}
