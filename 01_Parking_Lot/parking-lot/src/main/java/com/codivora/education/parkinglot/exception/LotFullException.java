package com.codivora.education.parkinglot.exception;

import com.codivora.education.parkinglot.domain.VehicleType;

public class LotFullException extends RuntimeException {
  public LotFullException(VehicleType type) {
    super("no free spot available for vehicle type " + type);
  }
}
