package com.codivora.education.ridesharing.observer;

public final class ConsoleTripObserver implements TripObserver {
  private final String audience;

  public ConsoleTripObserver(String audience) {
    this.audience = audience;
  }

  @Override
  public void onTripEvent(TripEvent event) {
    System.out.println(
        "    ["
            + audience
            + "] trip "
            + event.tripId()
            + " -> "
            + event.state()
            + " ("
            + event.detail()
            + ")");
  }
}
