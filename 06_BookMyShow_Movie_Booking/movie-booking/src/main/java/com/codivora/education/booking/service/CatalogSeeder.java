package com.codivora.education.booking.service;

import com.codivora.education.booking.domain.SampleData;
import com.codivora.education.booking.pricing.WeekendPricing;
import com.codivora.education.booking.repository.ShowRepository;
import jakarta.annotation.PostConstruct;
import java.time.ZoneId;
import org.springframework.stereotype.Component;

@Component
public class CatalogSeeder {
  private final ShowRepository showRepository;

  public CatalogSeeder(ShowRepository showRepository) {
    this.showRepository = showRepository;
  }

  @PostConstruct
  public void seed() {
    showRepository.save(SampleData.mumbaiDuneShow(new WeekendPricing(ZoneId.of("Asia/Kolkata"))));
  }
}
