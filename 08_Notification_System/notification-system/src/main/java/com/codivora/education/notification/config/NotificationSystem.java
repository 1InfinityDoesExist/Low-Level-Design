package com.codivora.education.notification.config;

import com.codivora.education.notification.dedup.DedupStore;
import com.codivora.education.notification.factory.ChannelRegistry;
import com.codivora.education.notification.observer.EventBus;
import com.codivora.education.notification.preference.PreferenceStore;
import com.codivora.education.notification.queue.DeadLetterQueue;
import com.codivora.education.notification.queue.DeliveryTracker;
import com.codivora.education.notification.queue.NotificationDispatcher;
import com.codivora.education.notification.service.NotificationService;
import com.codivora.education.notification.template.TemplateStore;

public record NotificationSystem(
    NotificationService service,
    EventBus eventBus,
    PreferenceStore preferences,
    TemplateStore templates,
    DedupStore dedup,
    ChannelRegistry registry,
    NotificationDispatcher dispatcher,
    DeadLetterQueue deadLetters,
    DeliveryTracker tracker) {}
