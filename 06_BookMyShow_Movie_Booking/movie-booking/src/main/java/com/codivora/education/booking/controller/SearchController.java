package com.codivora.education.booking.controller;

import com.codivora.education.booking.domain.SeatStatus;
import com.codivora.education.booking.domain.ShowSeat;
import com.codivora.education.booking.dto.ShowSummary;
import com.codivora.education.booking.service.SearchService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/shows")
public class SearchController {
  private final SearchService searchService;

  public SearchController(SearchService searchService) {
    this.searchService = searchService;
  }

  @GetMapping
  public List<ShowSummary> search(@RequestParam String city, @RequestParam String movie) {
    return searchService.search(city, movie).stream()
        .map(
            entry ->
                new ShowSummary(
                    entry.show().id(),
                    entry.show().movie().title(),
                    entry.cinema().name(),
                    entry.cinema().city(),
                    entry.show().startTime(),
                    availableSeats(entry.show().showSeats())))
        .toList();
  }

  private long availableSeats(List<ShowSeat> seats) {
    return seats.stream().filter(seat -> seat.status() == SeatStatus.AVAILABLE).count();
  }
}
