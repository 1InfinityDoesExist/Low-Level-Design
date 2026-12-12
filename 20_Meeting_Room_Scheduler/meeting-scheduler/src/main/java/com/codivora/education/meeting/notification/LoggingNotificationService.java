package com.codivora.education.meeting.notification;

import com.codivora.education.meeting.domain.User;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Service;

@Service
public class LoggingNotificationService implements NotificationService {
  private final List<String> log = new CopyOnWriteArrayList<>();

  @Override
  public void notify(List<User> users, String event) {
    users.forEach(user -> log.add(event + " -> " + user.email()));
  }

  public List<String> log() {
    return List.copyOf(log);
  }
}
