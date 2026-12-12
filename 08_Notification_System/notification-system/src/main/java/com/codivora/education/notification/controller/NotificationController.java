package com.codivora.education.notification.controller;

import com.codivora.education.notification.config.NotificationSystem;
import com.codivora.education.notification.domain.SendResult;
import com.codivora.education.notification.domain.User;
import com.codivora.education.notification.dto.DeadLetterResponse;
import com.codivora.education.notification.dto.EventRequest;
import com.codivora.education.notification.dto.PreferenceRequest;
import com.codivora.education.notification.observer.DomainEvent;
import com.codivora.education.notification.preference.UserPreference;
import com.codivora.education.notification.queue.DeadLetterQueue;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/notifications")
public class NotificationController {
  private final NotificationSystem system;

  public NotificationController(NotificationSystem system) {
    this.system = system;
  }

  @PostMapping("/events")
  public List<SendResult> publish(@Valid @RequestBody EventRequest request) {
    User user =
        new User(
            request.userId(),
            request.name(),
            request.email(),
            request.phone(),
            request.deviceToken());
    Map<String, Object> payload = request.payload() == null ? Map.of() : request.payload();
    return system.service().handle(new DomainEvent(request.eventType(), user, payload));
  }

  @PostMapping("/preferences")
  public UserPreference preferences(@Valid @RequestBody PreferenceRequest request) {
    UserPreference preference = new UserPreference(request.userId(), request.enabledChannels());
    system.preferences().save(preference);
    return preference;
  }

  @GetMapping("/deliveries")
  public List<SendResult> deliveries() {
    return system.tracker().results();
  }

  @GetMapping("/dead-letters")
  public List<DeadLetterResponse> deadLetters() {
    return system.deadLetters().entries().stream().map(NotificationController::toResponse).toList();
  }

  private static DeadLetterResponse toResponse(DeadLetterQueue.DeadLetter entry) {
    return new DeadLetterResponse(
        entry.task().notification().eventType(),
        entry.task().notification().recipient().id(),
        entry.result().channel().name(),
        entry.result().status().name(),
        entry.result().detail());
  }
}
