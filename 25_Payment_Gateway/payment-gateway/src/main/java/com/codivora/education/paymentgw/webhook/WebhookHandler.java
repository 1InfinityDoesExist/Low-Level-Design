package com.codivora.education.paymentgw.webhook;

import com.codivora.education.paymentgw.domain.Transaction;
import com.codivora.education.paymentgw.domain.TransactionState;
import com.codivora.education.paymentgw.ledger.Ledger;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class WebhookHandler {
  private final Set<String> seenEvents = ConcurrentHashMap.newKeySet();

  public String apply(WebhookEvent event, Transaction transaction, Ledger ledger) {
    if (event.eventId() == null || event.eventId().isBlank()) {
      return "rejected: bad signature";
    }
    if (!seenEvents.add(event.eventId())) {
      return "ignored: duplicate event " + event.eventId();
    }
    TransactionState target = targetFor(event.type());
    if (target == null) {
      return "ignored: unknown event type " + event.type();
    }
    TransactionState from = transaction.state();
    if (!transaction.transitionTo(target)) {
      return "ignored: stale/illegal transition " + from + " -> " + target;
    }
    ledger.record(transaction.id(), from, target, transaction.amount(), "webhook " + event.type());
    return "applied: " + from + " -> " + target;
  }

  private TransactionState targetFor(String type) {
    return switch (type) {
      case "payment.authorized" -> TransactionState.AUTHORIZED;
      case "payment.captured" -> TransactionState.CAPTURED;
      case "payment.failed" -> TransactionState.FAILED;
      case "payment.refunded" -> TransactionState.REFUNDED;
      default -> null;
    };
  }
}
