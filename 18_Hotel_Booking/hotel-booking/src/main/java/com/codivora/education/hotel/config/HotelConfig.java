package com.codivora.education.hotel.config;

import com.codivora.education.hotel.cancellation.CancellationPolicy;
import com.codivora.education.hotel.cancellation.FreeCancellationWindow;
import com.codivora.education.hotel.domain.Money;
import com.codivora.education.hotel.domain.RoomType;
import com.codivora.education.hotel.pricing.PricingStrategy;
import com.codivora.education.hotel.pricing.SeasonalWeekendPricing;
import com.codivora.education.hotel.service.HotelService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HotelConfig {
  @Bean
  public PricingStrategy pricingStrategy() {
    return new SeasonalWeekendPricing("1.2");
  }

  @Bean
  public CancellationPolicy cancellationPolicy() {
    return new FreeCancellationWindow(2, "50");
  }

  @Bean
  public CommandLineRunner seedRooms(HotelService hotelService) {
    return args -> {
      hotelService.registerRoomType(new RoomType("deluxe", "Deluxe", 3, 1, Money.of(5000)));
      hotelService.registerRoomType(new RoomType("suite", "Suite", 2, 0, Money.of(9000)));
    };
  }
}
