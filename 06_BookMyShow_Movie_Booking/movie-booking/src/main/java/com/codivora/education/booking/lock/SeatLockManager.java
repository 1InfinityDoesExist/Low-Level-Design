package com.codivora.education.booking.lock;

import com.codivora.education.booking.domain.Show;
import com.codivora.education.booking.domain.ShowSeat;
import com.codivora.education.booking.exception.SeatUnavailableException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import org.springframework.stereotype.Component;

@Component
public class SeatLockManager {
  private final SeatLock seatLock;

  public SeatLockManager(SeatLock seatLock) {
    this.seatLock = seatLock;
  }

  public List<ShowSeat> claimAll(
      Show show, List<String> seatIds, String userId, Instant expiresAt) {
    List<String> ordered = new ArrayList<>(new TreeSet<>(seatIds));
    List<ShowSeat> claimed = new ArrayList<>();
    for (String seatId : ordered) {
      ShowSeat seat = show.showSeat(seatId).orElseThrow(() -> new SeatUnavailableException(seatId));
      if (seatLock.acquire(seat, userId, expiresAt)) {
        claimed.add(seat);
      } else {
        releaseAll(claimed, userId);
        throw new SeatUnavailableException(seatId);
      }
    }
    return List.copyOf(claimed);
  }

  public void releaseAll(List<ShowSeat> seats, String userId) {
    seats.forEach(seat -> seatLock.release(seat, userId));
  }

  public int sweepExpired(Show show, Instant now) {
    int released = 0;
    for (ShowSeat seat : show.showSeats()) {
      if (seat.releaseIfExpired(now)) {
        released++;
      }
    }
    return released;
  }
}
