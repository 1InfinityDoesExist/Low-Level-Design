package com.codivora.education.elevator.scheduling;

import com.codivora.education.elevator.domain.ElevatorCar;
import com.codivora.education.elevator.domain.HallCall;
import java.util.List;

public interface SchedulingStrategy {
  ElevatorCar pickCar(HallCall call, List<ElevatorCar> cars);
}
