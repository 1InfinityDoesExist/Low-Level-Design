package com.codivora.education.splitwise.config;

import com.codivora.education.splitwise.simplify.DebtSimplifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SplitwiseConfig {
  @Bean
  public DebtSimplifier debtSimplifier() {
    return new DebtSimplifier();
  }
}
