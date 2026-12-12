package com.codivora.education.booking.repository;

import com.codivora.education.booking.domain.ScheduledShow;
import com.codivora.education.booking.domain.Show;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class ShowRepository {
  private final ConcurrentHashMap<String, ScheduledShow> byShowId = new ConcurrentHashMap<>();

  public void save(ScheduledShow scheduledShow) {
    byShowId.put(scheduledShow.show().id(), scheduledShow);
  }

  public Optional<Show> findShow(String showId) {
    return Optional.ofNullable(byShowId.get(showId)).map(ScheduledShow::show);
  }

  public List<ScheduledShow> search(String city, String movieTitle) {
    return byShowId.values().stream()
        .filter(entry -> entry.cinema().city().equalsIgnoreCase(city))
        .filter(entry -> entry.show().movie().title().equalsIgnoreCase(movieTitle))
        .collect(Collectors.toList());
  }
}
