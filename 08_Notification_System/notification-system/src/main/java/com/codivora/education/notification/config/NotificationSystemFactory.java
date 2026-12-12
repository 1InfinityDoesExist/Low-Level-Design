package com.codivora.education.notification.config;

import com.codivora.education.notification.channel.EmailChannel;
import com.codivora.education.notification.channel.NotificationChannel;
import com.codivora.education.notification.channel.PushChannel;
import com.codivora.education.notification.channel.SmsChannel;
import com.codivora.education.notification.channel.decorator.LoggingChannel;
import com.codivora.education.notification.channel.decorator.RateLimitedChannel;
import com.codivora.education.notification.channel.decorator.RetryingChannel;
import com.codivora.education.notification.dedup.DedupStore;
import com.codivora.education.notification.domain.ChannelType;
import com.codivora.education.notification.domain.Priority;
import com.codivora.education.notification.factory.ChannelRegistry;
import com.codivora.education.notification.observer.EventBus;
import com.codivora.education.notification.preference.PreferenceStore;
import com.codivora.education.notification.queue.DeadLetterQueue;
import com.codivora.education.notification.queue.DeliveryTracker;
import com.codivora.education.notification.queue.NotificationDispatcher;
import com.codivora.education.notification.service.NotificationService;
import com.codivora.education.notification.service.NotificationService.Routing;
import com.codivora.education.notification.template.Template;
import com.codivora.education.notification.template.TemplateStore;
import java.util.List;

public final class NotificationSystemFactory {
  private NotificationSystemFactory() {}

  public static NotificationSystem createHealthy() {
    ChannelRegistry registry = new ChannelRegistry();
    registry.register(decorate(new EmailChannel()));
    registry.register(decorate(new SmsChannel()));
    registry.register(decorate(new PushChannel()));

    DeadLetterQueue deadLetters = new DeadLetterQueue();
    DeliveryTracker tracker = new DeliveryTracker();
    NotificationDispatcher dispatcher =
        new NotificationDispatcher(registry, deadLetters, tracker, 100);
    dispatcher.start();

    TemplateStore templates = new TemplateStore();
    registerTemplates(templates);

    PreferenceStore preferences = new PreferenceStore();
    DedupStore dedup = new DedupStore();

    NotificationService service =
        new NotificationService(registry, templates, preferences, dedup, dispatcher, tracker);
    service.registerRouting(
        EventTypes.ORDER_SHIPPED,
        new Routing(
            Priority.MEDIUM, List.of(ChannelType.EMAIL, ChannelType.SMS, ChannelType.PUSH)));
    service.registerRouting(
        EventTypes.OTP_REQUESTED,
        new Routing(Priority.HIGH, List.of(ChannelType.SMS, ChannelType.EMAIL)));
    service.registerRouting(
        EventTypes.MARKETING_PROMO,
        new Routing(Priority.LOW, List.of(ChannelType.EMAIL, ChannelType.PUSH)));

    EventBus eventBus = new EventBus();
    eventBus.subscribe(EventTypes.ORDER_SHIPPED, service);
    eventBus.subscribe(EventTypes.OTP_REQUESTED, service);
    eventBus.subscribe(EventTypes.MARKETING_PROMO, service);

    return new NotificationSystem(
        service,
        eventBus,
        preferences,
        templates,
        dedup,
        registry,
        dispatcher,
        deadLetters,
        tracker);
  }

  private static NotificationChannel decorate(NotificationChannel core) {
    return new RateLimitedChannel(new RetryingChannel(new LoggingChannel(core), 3, 1L), 1000);
  }

  private static void registerTemplates(TemplateStore templates) {
    templates.register(
        new Template(
            EventTypes.ORDER_SHIPPED,
            ChannelType.EMAIL,
            "en",
            "Your order shipped",
            "Hi ${name}, order ${orderId} is on its way."));
    templates.register(
        new Template(
            EventTypes.ORDER_SHIPPED,
            ChannelType.SMS,
            "en",
            "",
            "${name}: order ${orderId} shipped."));
    templates.register(
        new Template(
            EventTypes.ORDER_SHIPPED,
            ChannelType.PUSH,
            "en",
            "Shipped",
            "Order ${orderId} is on the way."));
    templates.register(
        new Template(EventTypes.OTP_REQUESTED, ChannelType.SMS, "en", "", "Your OTP is ${code}."));
    templates.register(
        new Template(
            EventTypes.OTP_REQUESTED,
            ChannelType.EMAIL,
            "en",
            "Your code",
            "Hi ${name}, your OTP is ${code}."));
    templates.register(
        new Template(
            EventTypes.MARKETING_PROMO,
            ChannelType.EMAIL,
            "en",
            "A deal for you",
            "Hi ${name}, ${offer}"));
    templates.register(
        new Template(EventTypes.MARKETING_PROMO, ChannelType.PUSH, "en", "Offer", "${offer}"));
  }
}
