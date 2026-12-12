package com.codivora.education.notification.service;

import com.codivora.education.notification.dedup.DedupStore;
import com.codivora.education.notification.domain.ChannelType;
import com.codivora.education.notification.domain.Notification;
import com.codivora.education.notification.domain.Priority;
import com.codivora.education.notification.domain.SendResult;
import com.codivora.education.notification.factory.ChannelRegistry;
import com.codivora.education.notification.observer.DomainEvent;
import com.codivora.education.notification.observer.EventListener;
import com.codivora.education.notification.pipeline.DedupHandler;
import com.codivora.education.notification.pipeline.DispatchHandler;
import com.codivora.education.notification.pipeline.Handler;
import com.codivora.education.notification.pipeline.PipelineContext;
import com.codivora.education.notification.pipeline.PreferenceHandler;
import com.codivora.education.notification.pipeline.TemplateHandler;
import com.codivora.education.notification.pipeline.ValidationHandler;
import com.codivora.education.notification.preference.PreferenceStore;
import com.codivora.education.notification.queue.DeliveryTracker;
import com.codivora.education.notification.queue.NotificationDispatcher;
import com.codivora.education.notification.template.TemplateStore;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class NotificationService implements EventListener {
  public record Routing(Priority priority, List<ChannelType> channels) {}

  private final Handler chain;
  private final NotificationDispatcher dispatcher;
  private final DeliveryTracker tracker;
  private final Map<String, Routing> routings = new ConcurrentHashMap<>();
  private final Routing defaultRouting =
      new Routing(Priority.MEDIUM, List.of(ChannelType.EMAIL, ChannelType.SMS, ChannelType.PUSH));

  public NotificationService(
      ChannelRegistry registry,
      TemplateStore templates,
      PreferenceStore preferences,
      DedupStore dedupStore,
      NotificationDispatcher dispatcher,
      DeliveryTracker tracker) {
    this.dispatcher = dispatcher;
    this.tracker = tracker;
    Handler validation = new ValidationHandler(registry);
    validation
        .setNext(new TemplateHandler(templates))
        .setNext(new PreferenceHandler(preferences))
        .setNext(new DedupHandler(dedupStore))
        .setNext(new DispatchHandler(dispatcher));
    this.chain = validation;
  }

  public void registerRouting(String eventType, Routing routing) {
    routings.put(eventType, routing);
  }

  @Override
  public void onEvent(DomainEvent event) {
    handle(event);
  }

  public List<SendResult> handle(DomainEvent event) {
    Routing routing = routings.getOrDefault(event.type(), defaultRouting);
    Notification notification =
        Notification.builder()
            .to(event.user())
            .event(event.type())
            .payload(event.payload())
            .priority(routing.priority())
            .channels(routing.channels().toArray(ChannelType[]::new))
            .build();
    return send(notification);
  }

  public synchronized List<SendResult> send(Notification notification) {
    int before = tracker.results().size();
    notification
        .channels()
        .forEach(
            channel -> {
              PipelineContext context = new PipelineContext(notification, channel);
              chain.handle(context);
              context.shortCircuit().ifPresent(tracker::record);
            });
    dispatcher.awaitIdle();
    List<SendResult> all = tracker.results();
    return new ArrayList<>(all.subList(before, all.size()));
  }
}
