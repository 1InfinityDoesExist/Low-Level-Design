package com.codivora.education.hotel.availability;

import com.codivora.education.hotel.domain.DateRange;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Service;

@Service
public class InMemoryAvailabilityStore implements AvailabilityStore {
  private final ConcurrentHashMap<String, AtomicInteger> soldByNight = new ConcurrentHashMap<>();

  @Override
  public boolean reserveRange(String roomTypeId, DateRange range, int capacity) {
    List<LocalDate> reserved = new ArrayList<>();
    for (LocalDate night : range.nightsList()) {
      if (tryReserveNight(roomTypeId, night, capacity)) {
        reserved.add(night);
      } else {
        rollback(roomTypeId, reserved);
        return false;
      }
    }
    return true;
  }

  @Override
  public void releaseRange(String roomTypeId, DateRange range) {
    range
        .nightsList()
        .forEach(
            night ->
                counter(roomTypeId, night).updateAndGet(current -> current > 0 ? current - 1 : 0));
  }

  @Override
  public int sold(String roomTypeId, LocalDate night) {
    AtomicInteger counter = soldByNight.get(key(roomTypeId, night));
    return counter == null ? 0 : counter.get();
  }

  private boolean tryReserveNight(String roomTypeId, LocalDate night, int capacity) {
    AtomicInteger counter = counter(roomTypeId, night);
    while (true) {
      int current = counter.get();
      if (current >= capacity) {
        return false;
      }
      if (counter.compareAndSet(current, current + 1)) {
        return true;
      }
    }
  }

  private void rollback(String roomTypeId, List<LocalDate> reserved) {
    reserved.forEach(night -> counter(roomTypeId, night).decrementAndGet());
  }

  private AtomicInteger counter(String roomTypeId, LocalDate night) {
    return soldByNight.computeIfAbsent(key(roomTypeId, night), key -> new AtomicInteger());
  }

  private String key(String roomTypeId, LocalDate night) {
    return roomTypeId + "@" + night;
  }
}
