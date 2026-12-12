package com.codivora.education.booking.lock;

import com.codivora.education.booking.domain.ShowSeat;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class InMemorySeatLock implements SeatLock {
  @Override
  public boolean acquire(ShowSeat seat, String userId, Instant expiresAt) {
    return seat.tryHold(userId, expiresAt);
  }

  @Override
  public void release(ShowSeat seat, String userId) {
    seat.releaseHold(userId);
  }
}
