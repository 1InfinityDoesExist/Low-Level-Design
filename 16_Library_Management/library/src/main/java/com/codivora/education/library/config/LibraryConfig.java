package com.codivora.education.library.config;

import com.codivora.education.library.domain.Money;
import com.codivora.education.library.fine.CappedFineStrategy;
import com.codivora.education.library.fine.FineStrategy;
import com.codivora.education.library.service.LendingPolicy;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LibraryConfig {
  @Bean
  public Clock clock() {
    return Clock.systemDefaultZone();
  }

  @Bean
  public FineStrategy fineStrategy() {
    return new CappedFineStrategy(10L, 2L, 500L);
  }

  @Bean
  public LendingPolicy lendingPolicy() {
    return new LendingPolicy(14, 2, Money.rupees(1500));
  }
}
