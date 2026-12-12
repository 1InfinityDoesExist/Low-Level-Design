package com.codivora.education.parkinglot.observer;

import com.codivora.education.parkinglot.domain.SpotType;

public interface SpotObserver {
  void onChange(String spotId, SpotType type, SpotEvent event);
}
