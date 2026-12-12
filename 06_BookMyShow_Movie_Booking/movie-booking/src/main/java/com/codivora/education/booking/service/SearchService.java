package com.codivora.education.booking.service;

import com.codivora.education.booking.domain.ScheduledShow;
import com.codivora.education.booking.repository.ShowRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SearchService {
  private final ShowRepository showRepository;

  public SearchService(ShowRepository showRepository) {
    this.showRepository = showRepository;
  }

  public List<ScheduledShow> search(String city, String movieTitle) {
    return showRepository.search(city, movieTitle);
  }
}
