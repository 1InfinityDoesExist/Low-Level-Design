package com.codivora.education.paymentgw;

import com.codivora.education.paymentgw.domain.Money;
import com.codivora.education.paymentgw.domain.PaymentMethod;
import com.codivora.education.paymentgw.domain.PaymentRequest;
import com.codivora.education.paymentgw.domain.Transaction;
import com.codivora.education.paymentgw.exception.RefundNotAllowedException;
import com.codivora.education.paymentgw.idempotency.IdempotencyStore;
import com.codivora.education.paymentgw.ledger.Ledger;
import com.codivora.education.paymentgw.provider.PaymentProvider;
import com.codivora.education.paymentgw.provider.ProviderBehavior;
import com.codivora.education.paymentgw.provider.SimulatedProvider;
import com.codivora.education.paymentgw.retry.RetryPolicy;
import com.codivora.education.paymentgw.routing.ProcessorRouter;
import com.codivora.education.paymentgw.service.PaymentGateway;
import com.codivora.education.paymentgw.webhook.WebhookEvent;
import com.codivora.education.paymentgw.webhook.WebhookHandler;
import java.util.List;
import java.util.Set;

public final class PaymentGatewayDemo {
  private PaymentGatewayDemo() {}

  public static void main(String[] args) {
    happyPathDrill();
    idempotencyDrill();
    insufficientFundsDrill();
    timeoutVerifyDrill();
    retryBackoffDrill();
    failoverDrill();
    methodRoutingDrill();
    refundDrill();
    webhookDrill();
    ledgerDrill();
  }

  private static void happyPathDrill() {
    section("1. Happy path: authorize + capture through the provider adapter");
    SimulatedProvider stripe = card("Stripe");
    PaymentGateway gateway = gatewayWith(stripe);
    Transaction txn = gateway.charge(request("key-1", PaymentMethod.CARD, 500));
    print(
        "state = "
            + txn.state()
            + ", provider = "
            + txn.providerName().orElseThrow()
            + ", ref = "
            + txn.providerRef().orElseThrow());
  }

  private static void idempotencyDrill() {
    section("2. Idempotency: duplicate key replays the stored result, charges exactly once");
    SimulatedProvider stripe = card("Stripe");
    PaymentGateway gateway = gatewayWith(stripe);
    Transaction first = gateway.charge(request("key-dup", PaymentMethod.CARD, 500));
    Transaction replay = gateway.charge(request("key-dup", PaymentMethod.CARD, 500));
    print("first  -> " + first.id() + " " + first.state());
    print("replay -> " + replay.id() + " " + replay.state() + " (same transaction)");
    print("provider authorize calls = " + stripe.authorizeCalls() + " (money moved once)");
  }

  private static void insufficientFundsDrill() {
    section("3. Insufficient funds: a DECLINE is terminal, never retried");
    SimulatedProvider stripe = card("Stripe").script(ProviderBehavior.DECLINE);
    PaymentGateway gateway = gatewayWith(stripe);
    Transaction txn = gateway.charge(request("key-3", PaymentMethod.CARD, 500));
    print(
        "state = "
            + txn.state()
            + ", reason = "
            + txn.failureReason().orElseThrow()
            + ", attempts = "
            + txn.attempts()
            + " (no retry on a decline)");
  }

  private static void timeoutVerifyDrill() {
    section("4. Timeout != failure: verify-before-retry finds the charge, no double-charge");
    SimulatedProvider stripe = card("Stripe").script(ProviderBehavior.TIMEOUT_CHARGED);
    PaymentGateway gateway = gatewayWith(stripe);
    Transaction txn = gateway.authorize(request("key-4", PaymentMethod.CARD, 500));
    print("state = " + txn.state() + " (timeout, then status query confirmed the charge)");
    print(
        "provider authorize calls = "
            + stripe.authorizeCalls()
            + " (verified instead of blind-retrying -> charged once)");
  }

  private static void retryBackoffDrill() {
    section("5. Retryable error: exponential backoff + jitter, same key, succeeds on retry");
    SimulatedProvider stripe =
        card("Stripe").script(ProviderBehavior.ERROR, ProviderBehavior.APPROVE);
    PaymentGateway gateway = gatewayWith(stripe);
    Transaction txn = gateway.authorize(request("key-5", PaymentMethod.CARD, 500));
    print(
        "state = "
            + txn.state()
            + ", attempts = "
            + txn.attempts()
            + " (1 transient error, retried, approved)");
  }

  private static void failoverDrill() {
    section("6. Failover: primary keeps erroring, router falls over to the secondary");
    SimulatedProvider stripe =
        card("Stripe")
            .script(ProviderBehavior.ERROR, ProviderBehavior.ERROR, ProviderBehavior.ERROR);
    SimulatedProvider razorpay = card("Razorpay");
    PaymentGateway gateway = gatewayWith(stripe, razorpay);
    Transaction txn = gateway.authorize(request("key-6", PaymentMethod.CARD, 500));
    print(
        "provider = "
            + txn.providerName().orElseThrow()
            + ", state = "
            + txn.state()
            + ", attempts = "
            + txn.attempts()
            + " (3 on Stripe + 1 on Razorpay)");
  }

  private static void methodRoutingDrill() {
    section("7. Routing Strategy: provider chosen by payment method");
    SimulatedProvider stripe =
        new SimulatedProvider("Stripe", Set.of(PaymentMethod.CARD, PaymentMethod.WALLET));
    SimulatedProvider razorpay =
        new SimulatedProvider("Razorpay", Set.of(PaymentMethod.UPI, PaymentMethod.NETBANKING));
    PaymentGateway gateway = gatewayWith(stripe, razorpay);
    Transaction card = gateway.authorize(request("key-7a", PaymentMethod.CARD, 100));
    Transaction upi = gateway.authorize(request("key-7b", PaymentMethod.UPI, 100));
    print("CARD routed to " + card.providerName().orElseThrow());
    print("UPI  routed to " + upi.providerName().orElseThrow());
  }

  private static void refundDrill() {
    section("8. Refunds: partial, then full (CAPTURED -> REFUNDED); over-refund rejected");
    SimulatedProvider stripe = card("Stripe");
    PaymentGateway gateway = gatewayWith(stripe);
    Transaction txn = gateway.charge(request("key-8", PaymentMethod.CARD, 500));
    gateway.refund(txn.id(), Money.ofRupees(200));
    print("after partial refund: state = " + txn.state() + ", refunded = " + txn.refunded());
    try {
      gateway.refund(txn.id(), Money.ofRupees(400));
    } catch (RefundNotAllowedException e) {
      print("over-refund rejected -> " + e.getMessage());
    }
    gateway.refund(txn.id(), Money.ofRupees(300));
    print("after full refund: state = " + txn.state() + ", refunded = " + txn.refunded());
  }

  private static void webhookDrill() {
    section("9. Webhook idempotency: dedupe by event id, forward-only transitions");
    SimulatedProvider stripe = card("Stripe");
    PaymentGateway gateway = gatewayWith(stripe);
    Transaction txn = gateway.authorize(request("key-9", PaymentMethod.CARD, 500));
    print(
        "capture webhook       -> "
            + gateway.applyWebhook(new WebhookEvent("evt-1", "payment.captured", txn.id())));
    print(
        "duplicate webhook     -> "
            + gateway.applyWebhook(new WebhookEvent("evt-1", "payment.captured", txn.id())));
    print(
        "stale authorize event -> "
            + gateway.applyWebhook(new WebhookEvent("evt-2", "payment.authorized", txn.id())));
    print("final state = " + txn.state());
  }

  private static void ledgerDrill() {
    section("10. Append-only ledger: every state change is an audit line");
    SimulatedProvider stripe = card("Stripe");
    PaymentGateway gateway = gatewayWith(stripe);
    Transaction txn = gateway.charge(request("key-10", PaymentMethod.CARD, 500));
    gateway.refund(txn.id(), Money.ofRupees(500));
    gateway
        .ledger()
        .entriesFor(txn.id())
        .forEach(
            entry ->
                print(
                    (entry.from() == null ? "(new)" : entry.from())
                        + " -> "
                        + entry.to()
                        + " : "
                        + entry.detail()));
  }

  private static SimulatedProvider card(String name) {
    return new SimulatedProvider(name, Set.of(PaymentMethod.CARD, PaymentMethod.WALLET));
  }

  private static PaymentGateway gatewayWith(PaymentProvider... providers) {
    ProcessorRouter router = new ProcessorRouter(List.of(providers));
    return new PaymentGateway(
        router, new IdempotencyStore(), new Ledger(), new RetryPolicy(3, 2), new WebhookHandler());
  }

  private static PaymentRequest request(String key, PaymentMethod method, long rupees) {
    return new PaymentRequest(key, "merchant-1", Money.ofRupees(rupees), "INR", method, "tok_visa");
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
