package com.codivora.education.elevator.domain;

public enum ElevatorState {
  IDLE {
    @Override
    public ElevatorState next(ElevatorCar car) {
      if (!car.hasStops()) {
        return IDLE;
      }
      if (car.stopsAtCurrentFloor()) {
        car.serveCurrentFloor();
        return DOORS_OPEN;
      }
      return car.chooseDirectionState();
    }
  },
  MOVING_UP {
    @Override
    public ElevatorState next(ElevatorCar car) {
      if (car.stopsAtCurrentFloor()) {
        car.serveCurrentFloor();
        return DOORS_OPEN;
      }
      if (car.hasStopStrictlyAbove()) {
        car.moveUp();
        return MOVING_UP;
      }
      if (car.hasStopStrictlyBelow()) {
        return MOVING_DOWN;
      }
      return IDLE;
    }
  },
  MOVING_DOWN {
    @Override
    public ElevatorState next(ElevatorCar car) {
      if (car.stopsAtCurrentFloor()) {
        car.serveCurrentFloor();
        return DOORS_OPEN;
      }
      if (car.hasStopStrictlyBelow()) {
        car.moveDown();
        return MOVING_DOWN;
      }
      if (car.hasStopStrictlyAbove()) {
        return MOVING_UP;
      }
      return IDLE;
    }
  },
  DOORS_OPEN {
    @Override
    public ElevatorState next(ElevatorCar car) {
      car.closeDoors();
      if (!car.hasStops()) {
        return IDLE;
      }
      if (car.direction() == Direction.UP && car.hasStopStrictlyAbove()) {
        return MOVING_UP;
      }
      if (car.direction() == Direction.DOWN && car.hasStopStrictlyBelow()) {
        return MOVING_DOWN;
      }
      return car.chooseDirectionState();
    }
  };

  public abstract ElevatorState next(ElevatorCar car);
}
