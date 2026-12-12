# Payment Gateway (LLD)

Runnable Spring Boot module for the payment-gateway deep-dive: take a payment through the
right processor, **exactly once**, even when the network lies. It is HLD-P 13's
exactly-once machinery in one process.

## What it demonstrates
- **Processor routing (Strategy + Adapter)**: `PaymentProvider` is the neutral interface;
  `SimulatedProvider` is an adapter; `ProcessorRouter` picks a provider by method/health and
  forms a **failover chain** (primary errors -> secondary).
- **Idempotency (the double-charge guard)**: a client-generated key + unique-insert
  (`IdempotencyStore.tryInsert`) + stored-response replay; the same key is passed downstream
  so the processor dedupes too. A duplicate request charges exactly once.
- **Transaction state machine**: `TransactionState`
  `INITIATED -> PROCESSING -> AUTHORIZED -> CAPTURED -> REFUNDED`, with `FAILED` and
  `PENDING`; illegal transitions are rejected (guarded CAS in `Transaction`).
- **Verify-before-retry**: a `ProviderTimeoutException` (no answer) is NOT a failure - the
  gateway queries `provider.status(key)` and, if the charge already happened, does **not**
  re-charge. Blind-retrying a timeout is the cardinal double-charge sin.
- **Retry with backoff + jitter**: retryable errors are retried with exponential backoff
  and the **same idempotency key**; declines are terminal (never retried).
- **Refunds**: partial and full (`CAPTURED -> REFUNDED`); over-refund is rejected.
- **Webhooks**: `WebhookHandler` verifies, dedupes by `event_id`, and applies **forward-only**
  transitions (a duplicate or stale callback is ignored).
- **Append-only ledger**: every state change is an audit line for reconciliation.
- **Money** is `BigDecimal`.

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp payment-gateway/target/classes com.codivora.education.paymentgw.PaymentGatewayDemo
```
Ten drills: happy path, idempotent replay, insufficient-funds decline, timeout
verify-before-retry, retry+backoff, failover, method routing, refunds, webhook idempotency,
and the ledger audit trail.

## Run the REST service
```
mvn -q -o spring-boot:run
./curl.sh
```
Endpoints: `POST /payments` (charge with a client idempotencyKey), `POST /payments/{id}/capture`,
`POST /payments/{id}/refund?amount=`, `GET /payments/{id}`, `POST /webhooks`. Providers
Stripe (CARD/WALLET) and Razorpay (UPI/NETBANKING/CARD) are seeded; a repeated idempotency
key replays the stored transaction (no double charge).
