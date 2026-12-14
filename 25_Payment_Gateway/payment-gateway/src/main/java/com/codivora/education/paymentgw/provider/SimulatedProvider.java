package com.codivora.education.paymentgw.provider;

import com.codivora.education.paymentgw.domain.Money;
import com.codivora.education.paymentgw.domain.PaymentMethod;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

public final class SimulatedProvider implements PaymentProvider {
  private final String name;
  private final Set<PaymentMethod> supported;
  private final Map<ProviderBehavior, Function<ProviderRequest, ProviderResponse>> behaviors =
      new EnumMap<>(ProviderBehavior.class);
  private final Queue<ProviderBehavior> script = new ConcurrentLinkedQueue<>();
  private final Map<String, ProviderResponse> chargesByKey = new ConcurrentHashMap<>();
  private final AtomicInteger refCounter = new AtomicInteger();
  private final AtomicInteger authorizeCalls = new AtomicInteger();
  private volatile boolean healthy = true;

  public SimulatedProvider(String name, Set<PaymentMethod> supported) {
    this.name = name;
    this.supported = Set.copyOf(supported);
    behaviors.put(
        ProviderBehavior.APPROVE,
        request -> record(request.idempotencyKey(), ProviderResponse.approved(newRef())));
    behaviors.put(
        ProviderBehavior.DECLINE,
        request ->
            record(request.idempotencyKey(), ProviderResponse.declined("insufficient funds")));
    behaviors.put(
        ProviderBehavior.ERROR, request -> ProviderResponse.error("processor 503 unavailable"));
    behaviors.put(
        ProviderBehavior.TIMEOUT_CHARGED,
        request -> {
          record(request.idempotencyKey(), ProviderResponse.approved(newRef()));
          throw new ProviderTimeoutException(name + " timed out (charge actually succeeded)");
        });
    behaviors.put(
        ProviderBehavior.TIMEOUT_LOST,
        request -> {
          throw new ProviderTimeoutException(name + " timed out (nothing charged)");
        });
  }

  public SimulatedProvider script(ProviderBehavior... behaviors) {
    Arrays.stream(behaviors).forEach(script::add);
    return this;
  }

  public void setHealthy(boolean value) {
    this.healthy = value;
  }

  public int authorizeCalls() {
    return authorizeCalls.get();
  }

  @Override
  public String name() {
    return name;
  }

  @Override
  public boolean supports(PaymentMethod method) {
    return supported.contains(method);
  }

  @Override
  public boolean isHealthy() {
    return healthy;
  }

  @Override
  public ProviderResponse authorize(ProviderRequest request) {
    authorizeCalls.incrementAndGet();
    ProviderResponse existing = chargesByKey.get(request.idempotencyKey());
    if (existing != null) {
      return existing;
    }
    ProviderBehavior behavior = nextBehavior();
    return behaviors.get(behavior).apply(request);
  }

  @Override
  public ProviderResponse capture(String providerRef, Money amount) {
    return ProviderResponse.approved(providerRef);
  }

  @Override
  public ProviderResponse refund(String providerRef, Money amount) {
    return ProviderResponse.approved(providerRef);
  }

  @Override
  public ProviderResponse status(String idempotencyKey) {
    ProviderResponse response = chargesByKey.get(idempotencyKey);
    return response != null ? response : ProviderResponse.error("no charge recorded");
  }

  private ProviderBehavior nextBehavior() {
    ProviderBehavior behavior = script.poll();
    return behavior != null ? behavior : ProviderBehavior.APPROVE;
  }

  private ProviderResponse record(String key, ProviderResponse response) {
    chargesByKey.put(key, response);
    return response;
  }

  private String newRef() {
    return name + "-ref-" + refCounter.incrementAndGet();
  }
}
