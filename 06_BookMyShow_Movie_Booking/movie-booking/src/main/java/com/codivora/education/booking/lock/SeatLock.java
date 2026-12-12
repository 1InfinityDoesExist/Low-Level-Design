package com.codivora.education.booking.lock;

import com.codivora.education.booking.domain.ShowSeat;
import java.time.Instant;

public interface SeatLock {
  boolean acquire(ShowSeat seat, String userId, Instant expiresAt);

  void release(ShowSeat seat, String userId);
}
