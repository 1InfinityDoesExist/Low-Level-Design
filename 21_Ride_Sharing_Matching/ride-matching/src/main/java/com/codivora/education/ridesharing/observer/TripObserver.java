package com.codivora.education.ridesharing.observer;

public interface TripObserver {
  void onTripEvent(TripEvent event);
}
