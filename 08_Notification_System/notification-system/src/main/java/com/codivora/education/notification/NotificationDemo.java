package com.codivora.education.notification;

import com.codivora.education.notification.channel.NotificationChannel;
import com.codivora.education.notification.channel.PushChannel;
import com.codivora.education.notification.channel.SmsChannel;
import com.codivora.education.notification.channel.decorator.LoggingChannel;
import com.codivora.education.notification.channel.decorator.RateLimitedChannel;
import com.codivora.education.notification.channel.decorator.RetryingChannel;
import com.codivora.education.notification.config.EventTypes;
import com.codivora.education.notification.config.NotificationSystem;
import com.codivora.education.notification.config.NotificationSystemFactory;
import com.codivora.education.notification.domain.ChannelType;
import com.codivora.education.notification.domain.Message;
import com.codivora.education.notification.domain.Notification;
import com.codivora.education.notification.domain.Priority;
import com.codivora.education.notification.domain.SendResult;
import com.codivora.education.notification.domain.User;
import com.codivora.education.notification.factory.ChannelRegistry;
import com.codivora.education.notification.observer.DomainEvent;
import com.codivora.education.notification.observer.EventListener;
import com.codivora.education.notification.preference.UserPreference;
import com.codivora.education.notification.queue.DeadLetterQueue;
import com.codivora.education.notification.queue.DeliveryTracker;
import com.codivora.education.notification.queue.NotificationDispatcher;
import com.codivora.education.notification.queue.SendTask;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.IntStream;

public final class NotificationDemo {
  private NotificationDemo() {}

  public static void main(String[] args) {
    NotificationSystem system = NotificationSystemFactory.createHealthy();
    observerStrategyFactory(system);
    preferencesOptOut(system);
    dedupMarkBeforeSend(system);
    templateLocaleFallback(system);
    system.dispatcher().stop();

    retryWithBackoff();
    deadLetter();
    decoratorOrdering();
    priorityLanes();
    boundedQueueBackpressure();
  }

  private static void observerStrategyFactory(NotificationSystem system) {
    section("1. Observer + Strategy + Factory + Builder: an event fans out to 3 channels");
    EventListener analytics = event -> print("analytics observed " + event.type());
    system.eventBus().subscribe(EventTypes.ORDER_SHIPPED, analytics);
    User alice = new User("alice", "Alice", "alice@shop.com", "+15550001", "device-alice");
    DomainEvent event = new DomainEvent(EventTypes.ORDER_SHIPPED, alice, Map.of("orderId", "A12"));
    int before = system.tracker().results().size();
    system.eventBus().publish(event);
    printResults(tail(system.tracker().results(), before));
  }

  private static void preferencesOptOut(NotificationSystem system) {
    section("2. Preferences: user opted out of SMS -> SMS skipped, others still sent");
    User bob = new User("bob", "Bob", "bob@shop.com", "+15550002", "device-bob");
    system
        .preferences()
        .save(new UserPreference("bob", EnumSet.of(ChannelType.EMAIL, ChannelType.PUSH)));
    List<SendResult> results =
        system
            .service()
            .handle(new DomainEvent(EventTypes.ORDER_SHIPPED, bob, Map.of("orderId", "B7")));
    printResults(results);
  }

  private static void dedupMarkBeforeSend(NotificationSystem system) {
    section("3. Dedup (mark-before-send): re-publishing the same event sends nothing");
    User alice = new User("alice", "Alice", "alice@shop.com", "+15550001", "device-alice");
    List<SendResult> results =
        system
            .service()
            .handle(new DomainEvent(EventTypes.ORDER_SHIPPED, alice, Map.of("orderId", "A12")));
    printResults(results);
  }

  private static void templateLocaleFallback(NotificationSystem system) {
    section("4. Template locale fallback: no 'fr' template -> fall back to 'en', still sends");
    User chloe = new User("chloe", "Chloe", "chloe@shop.com", "+15550003", "device-chloe");
    Notification notification =
        Notification.builder()
            .to(chloe)
            .event(EventTypes.ORDER_SHIPPED)
            .payload(Map.of("orderId", "C9"))
            .priority(Priority.MEDIUM)
            .channels(ChannelType.EMAIL)
            .locale("fr")
            .build();
    printResults(system.service().send(notification));
  }

  private static void retryWithBackoff() {
    section("5. Decorator retry + backoff: flaky push fails twice, succeeds on attempt 3");
    LoggingChannel logging = new LoggingChannel(new PushChannel(2));
    NotificationChannel push = new RetryingChannel(logging, 3, 1L);
    SendResult result = push.send(sampleNotification(ChannelType.PUSH), sampleMessage());
    print("result -> " + describe(result));
    logging.log().forEach(NotificationDemo::print);
  }

  private static void deadLetter() {
    section("6. Dead-letter: permanent failure and exhausted retries route to DLQ");
    NotificationChannel sms = new RetryingChannel(new SmsChannel(), 3, 1L);
    User noPhone = new User("dan", "Dan", "dan@shop.com", "", "device-dan");
    SendResult permanent =
        sms.send(
            Notification.builder()
                .to(noPhone)
                .event(EventTypes.OTP_REQUESTED)
                .channels(ChannelType.SMS)
                .build(),
            sampleMessage());
    print("permanent (bad number) -> " + describe(permanent));
    NotificationChannel push = new RetryingChannel(new PushChannel(9), 3, 1L);
    SendResult exhausted = push.send(sampleNotification(ChannelType.PUSH), sampleMessage());
    print("transient x9, cap 3 -> " + describe(exhausted));
  }

  private static void decoratorOrdering() {
    section("7. Decorator ordering: rate-limit OUTSIDE retry -> a retry burst costs ONE token");
    RateLimitedChannel limited =
        new RateLimitedChannel(new RetryingChannel(new PushChannel(1), 3, 1L), 2);
    SendResult first = limited.send(sampleNotification(ChannelType.PUSH), sampleMessage());
    print(
        "send 1 (inner retried once) -> "
            + describe(first)
            + ", tokens left "
            + limited.availableTokens());
    SendResult second = limited.send(sampleNotification(ChannelType.PUSH), sampleMessage());
    print("send 2 -> " + describe(second) + ", tokens left " + limited.availableTokens());
    SendResult third = limited.send(sampleNotification(ChannelType.PUSH), sampleMessage());
    print("send 3 (over cap) -> " + describe(third));
  }

  private static void priorityLanes() {
    section("8. Priority lanes: OTP (HIGH) jumps ahead of marketing (LOW) already queued");
    List<String> order = new CopyOnWriteArrayList<>();
    ChannelRegistry registry = new ChannelRegistry();
    registry.register(recordingChannel(order));
    NotificationDispatcher dispatcher =
        new NotificationDispatcher(registry, new DeadLetterQueue(), new DeliveryTracker(), 100);
    IntStream.rangeClosed(1, 3)
        .forEach(i -> dispatcher.submit(task("MARKETING_" + i, Priority.LOW)));
    dispatcher.submit(task("OTP", Priority.HIGH));
    dispatcher.start();
    dispatcher.awaitIdle();
    dispatcher.stop();
    print("drain order -> " + order);
  }

  private static void boundedQueueBackpressure() {
    section("9. Bounded queue: capacity 2, third submit is rejected (backpressure)");
    NotificationDispatcher dispatcher =
        new NotificationDispatcher(
            new ChannelRegistry(), new DeadLetterQueue(), new DeliveryTracker(), 2);
    print("submit 1 accepted -> " + dispatcher.submit(task("m1", Priority.LOW)));
    print("submit 2 accepted -> " + dispatcher.submit(task("m2", Priority.LOW)));
    print("submit 3 accepted -> " + dispatcher.submit(task("m3", Priority.LOW)));
    dispatcher.stop();
  }

  private static NotificationChannel recordingChannel(List<String> order) {
    return new NotificationChannel() {
      @Override
      public SendResult send(Notification notification, Message message) {
        order.add(notification.priority() + ":" + notification.eventType());
        return SendResult.sent(ChannelType.PUSH, 1);
      }

      @Override
      public ChannelType type() {
        return ChannelType.PUSH;
      }
    };
  }

  private static SendTask task(String eventType, Priority priority) {
    Notification notification =
        Notification.builder()
            .to(new User("u", "U", "u@shop.com", "+1", "device"))
            .event(eventType)
            .priority(priority)
            .channels(ChannelType.PUSH)
            .build();
    return new SendTask(notification, ChannelType.PUSH, sampleMessage(), priority);
  }

  private static Notification sampleNotification(ChannelType channel) {
    return Notification.builder()
        .to(new User("sam", "Sam", "sam@shop.com", "+15550009", "device-sam"))
        .event(EventTypes.ORDER_SHIPPED)
        .channels(channel)
        .build();
  }

  private static Message sampleMessage() {
    return new Message("Update", "Your order shipped.");
  }

  private static void printResults(List<SendResult> results) {
    results.forEach(result -> print(describe(result)));
  }

  private static String describe(SendResult result) {
    return result.channel()
        + " -> "
        + result.status()
        + " ("
        + result.attempts()
        + " attempt(s): "
        + result.detail()
        + ")";
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }

  private static List<SendResult> tail(List<SendResult> all, int from) {
    return new ArrayList<>(all.subList(from, all.size()));
  }
}
