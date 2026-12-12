package com.codivora.education.notification.queue;

import com.codivora.education.notification.domain.ChannelType;
import com.codivora.education.notification.domain.Message;
import com.codivora.education.notification.domain.Notification;
import com.codivora.education.notification.domain.Priority;

public record SendTask(
    Notification notification, ChannelType channel, Message message, Priority priority) {}
