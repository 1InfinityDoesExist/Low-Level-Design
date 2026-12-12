# Payment Gateway — Spring Boot Examples

Aggregator for the payment-gateway LLD. One module:

- **payment-gateway** — processor routing (Strategy + Adapter) with failover, client-key
  idempotency (unique-insert + replay), a transaction state machine, verify-before-retry on
  timeout, retry with backoff + jitter, refunds, idempotent webhooks, and an append-only
  ledger. Ships both a `main()` trace demo and a REST service with `curl.sh`.

```
mvn -q -o compile
java -cp payment-gateway/target/classes com.codivora.education.paymentgw.PaymentGatewayDemo
mvn -q -o spring-boot:run   # then ./payment-gateway/curl.sh
```
