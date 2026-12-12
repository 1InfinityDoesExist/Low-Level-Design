package com.codivora.education.parkinglot.config;

import com.codivora.education.parkinglot.assignment.SpotAssignmentStrategy;
import com.codivora.education.parkinglot.domain.EvSpot;
import com.codivora.education.parkinglot.domain.ParkingFloor;
import com.codivora.education.parkinglot.domain.ParkingLot;
import com.codivora.education.parkinglot.domain.ParkingSpot;
import com.codivora.education.parkinglot.domain.SpotType;
import com.codivora.education.parkinglot.pricing.PricingStrategy;
import java.util.List;

public final class LotBuilder {
  private LotBuilder() {}

  public static ParkingLot smallLot(SpotAssignmentStrategy assigner, PricingStrategy pricing) {
    ParkingFloor floor = new ParkingFloor("F1");
    floor
        .addSpot(new ParkingSpot("F1-C1", SpotType.COMPACT, 2))
        .addSpot(new ParkingSpot("F1-C2", SpotType.COMPACT, 5))
        .addSpot(new ParkingSpot("F1-L1", SpotType.LARGE, 3))
        .addSpot(new ParkingSpot("F1-L2", SpotType.LARGE, 8))
        .addSpot(new ParkingSpot("F1-H1", SpotType.HANDICAPPED, 1))
        .addSpot(new EvSpot("F1-E1", 4));
    return new ParkingLot(List.of(floor), assigner, pricing);
  }
}
