package com.codivora.education.notification.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SystemConfig {
  @Bean
  public NotificationSystem notificationSystem() {
    return NotificationSystemFactory.createHealthy();
  }
}
