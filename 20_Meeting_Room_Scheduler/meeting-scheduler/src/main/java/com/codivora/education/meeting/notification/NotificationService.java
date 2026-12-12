package com.codivora.education.meeting.notification;

import com.codivora.education.meeting.domain.User;
import java.util.List;

public interface NotificationService {
  void notify(List<User> users, String event);
}
