package com.codivora.education.parkinglot.config;

import com.codivora.education.parkinglot.assignment.NearestFirstAssignment;
import com.codivora.education.parkinglot.domain.EntrancePanel;
import com.codivora.education.parkinglot.domain.ExitPanel;
import com.codivora.education.parkinglot.domain.Money;
import com.codivora.education.parkinglot.domain.ParkingLot;
import com.codivora.education.parkinglot.pricing.PricingStrategy;
import com.codivora.education.parkinglot.pricing.SlabbedPricing;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ParkingConfig {
  @Bean
  public ParkingLot parkingLot() {
    PricingStrategy pricing = new SlabbedPricing(Money.ofRupees(40), Money.ofRupees(20), 2L, 15);
    return LotBuilder.smallLot(new NearestFirstAssignment(), pricing);
  }

  @Bean
  public EntrancePanel entrancePanel(ParkingLot parkingLot) {
    return new EntrancePanel("gate-in-1", parkingLot);
  }

  @Bean
  public ExitPanel exitPanel(ParkingLot parkingLot) {
    return new ExitPanel("gate-out-1", parkingLot);
  }
}
