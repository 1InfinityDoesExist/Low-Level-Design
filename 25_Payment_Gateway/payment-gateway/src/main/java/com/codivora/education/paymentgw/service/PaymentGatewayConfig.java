package com.codivora.education.paymentgw.service;

import com.codivora.education.paymentgw.domain.PaymentMethod;
import com.codivora.education.paymentgw.idempotency.IdempotencyStore;
import com.codivora.education.paymentgw.ledger.Ledger;
import com.codivora.education.paymentgw.provider.SimulatedProvider;
import com.codivora.education.paymentgw.retry.RetryPolicy;
import com.codivora.education.paymentgw.routing.ProcessorRouter;
import com.codivora.education.paymentgw.webhook.WebhookHandler;
import java.util.List;
import java.util.Set;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PaymentGatewayConfig {
  @Bean
  public ProcessorRouter processorRouter() {
    SimulatedProvider stripe =
        new SimulatedProvider("Stripe", Set.of(PaymentMethod.CARD, PaymentMethod.WALLET));
    SimulatedProvider razorpay =
        new SimulatedProvider(
            "Razorpay", Set.of(PaymentMethod.CARD, PaymentMethod.UPI, PaymentMethod.NETBANKING));
    return new ProcessorRouter(List.of(stripe, razorpay));
  }

  @Bean
  public IdempotencyStore idempotencyStore() {
    return new IdempotencyStore();
  }

  @Bean
  public Ledger ledger() {
    return new Ledger();
  }

  @Bean
  public RetryPolicy retryPolicy() {
    return new RetryPolicy(3, 5);
  }

  @Bean
  public WebhookHandler webhookHandler() {
    return new WebhookHandler();
  }
}
