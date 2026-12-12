package com.codivora.education.fooddelivery.service;

import com.codivora.education.fooddelivery.assignment.AssignmentStrategy;
import com.codivora.education.fooddelivery.assignment.HybridStrategy;
import com.codivora.education.fooddelivery.geo.GeoIndex;
import com.codivora.education.fooddelivery.geo.GridGeoIndex;
import com.codivora.education.fooddelivery.pricing.CompositePricing;
import com.codivora.education.fooddelivery.pricing.PricingStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FoodDeliveryConfig {
  @Bean
  public GeoIndex geoIndex() {
    return new GridGeoIndex(0.01, 5);
  }

  @Bean
  public AssignmentStrategy assignmentStrategy() {
    return new HybridStrategy(1.0, 1.0, 0.5);
  }

  @Bean
  public PricingStrategy pricingStrategy() {
    return new CompositePricing(20.0, 5.0);
  }
}
