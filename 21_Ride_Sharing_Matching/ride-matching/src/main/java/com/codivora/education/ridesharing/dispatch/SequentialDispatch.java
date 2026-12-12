package com.codivora.education.ridesharing.dispatch;

import com.codivora.education.ridesharing.domain.Driver;
import com.codivora.education.ridesharing.domain.OfferOutcome;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class SequentialDispatch implements DispatchStrategy {
  @Override
  public DispatchResult offer(List<Driver> ranked) {
    List<OfferAttempt> attempts = new ArrayList<>();
    for (Driver driver : ranked) {
      if (!driver.claim()) {
        continue;
      }
      OfferOutcome outcome = driver.respondToOffer();
      attempts.add(new OfferAttempt(driver.id(), outcome));
      if (outcome == OfferOutcome.ACCEPTED) {
        driver.acceptOffer();
        return new DispatchResult(Optional.of(driver), attempts);
      }
      driver.releaseOffer();
    }
    return new DispatchResult(Optional.empty(), attempts);
  }

  @Override
  public String name() {
    return "sequential-offer";
  }
}
